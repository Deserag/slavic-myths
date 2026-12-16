param(
 [ValidatePattern('^[a-z0-9-]+$')][string]$Name,
 [long]$Seed=30001,
 [ValidateSet('census','yaga-flat','yaga-slope','yaga-cliff','yaga-forest','yaga-restart','baseline','story','legacy','survey')][string]$Mode='census',
 [switch]$Resume,[switch]$SkipBuild,[switch]$ReceiptOnly
)
$ErrorActionPreference='Stop'
$qaRoot=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$qaWork=[IO.Path]::GetFullPath((Join-Path $qaRoot 'work'))
$qaDirectory=[IO.Path]::GetFullPath((Join-Path $qaWork ('issue300-'+$Name)))
if(-not $Name -or -not $qaDirectory.StartsWith($qaWork+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'Invalid isolated world path'}
function Test-QaReceipt {
 $qaResult=Join-Path $qaDirectory $(if($Mode -eq 'census'){'census300.json'}elseif($Mode.StartsWith('yaga')){'yaga300-'+$Mode+'.json'}elseif($Mode -eq 'story'){'story300.json'}elseif($Mode -eq 'legacy'){'legacy300.json'}elseif($Mode -eq 'survey'){'survey300.json'}else{'worldgen300.json'})
 if(-not (Test-Path -LiteralPath $qaResult)){throw 'Server produced no receipt'}
 $qaReceipt=Get-Content -LiteralPath $qaResult -Raw | ConvertFrom-Json
 if($qaReceipt.error){throw ('Native scenario failed: '+$qaReceipt.error)}
 if($Mode -eq 'census'){
  $samples=@($qaReceipt.samples)
  if($samples.Count -ne 4){throw "Incomplete census: $($samples.Count)/4 regions; see $qaResult"}
  $regions=@(foreach($sample in $samples){
   $coords=@($sample.region)
   if($coords.Count -ne 2){throw 'Invalid census coordinate pair'}
   foreach($coord in $coords){
    if(($coord -isnot [int] -and $coord -isnot [long] -and $coord -isnot [double] -and $coord -isnot [decimal]) -or ($coord -ne 0 -and $coord -ne 1)){
     throw "Invalid census region coordinate: $coord"
    }
   }
   '{0},{1}' -f ([int]$coords[0]),([int]$coords[1])
  })
  $regions=@($regions | Sort-Object -Unique)
  if(($regions -join ';') -ne '0,0;0,1;1,0;1,1'){throw "Unexpected census regions: $($regions -join ';')"}
  if([long]$qaReceipt.seed -ne $Seed){throw "Census seed mismatch: expected $Seed, got $($qaReceipt.seed)"}
  $failed=@($samples | Where-Object {$_.status -notlike 'PASS*'})
  if($failed.Count -gt 0){
   $failed | ConvertTo-Json -Depth 12 | Out-Host
   throw "Census failed in $($failed.Count)/4 regions; see $qaResult"
  }
  Write-Host 'PASS census: all four regions verified'
 }
 if($Mode -eq 'story' -and $qaReceipt.status -ne 'PASS_STORY_SERVICE_ONLY'){throw 'Story placement service failed'}
 if($Mode.StartsWith('yaga') -and $qaReceipt.status -ne 'PASS_SCOPED_FIXTURE'){throw 'Yaga scenario has failed checks'}
 Write-Output $qaResult
}
if($ReceiptOnly){
 Write-Host 'Receipt-only validation; no build, no Minecraft launch'
 Test-QaReceipt
 return
}
$qaGames=Get-CimInstance Win32_Process | Where-Object { $_.Name -match '^javaw?\.exe$' -and $_.CommandLine -match 'net\.neoforged\.devlaunch\.Main|org\.multimc\.EntryPoint|cpw\.mods\.bootstraplauncher' }
if($qaGames){throw 'A Minecraft process already exists; no second process will be started'}
$qaMarker=Join-Path $qaDirectory '.issue300-owned'
if(Test-Path -LiteralPath $qaDirectory){if(-not $Resume -or -not (Test-Path -LiteralPath $qaMarker)){throw 'Existing world requires Resume and its ownership marker'}}
else{
 New-Item -ItemType Directory -Path $qaDirectory | Out-Null
 Set-Content -LiteralPath $qaMarker 'Disposable #300 world, no user saves or PolyMC.'
 Set-Content -LiteralPath (Join-Path $qaDirectory 'eula.txt') 'eula=true'
 Set-Content -LiteralPath (Join-Path $qaDirectory 'server.properties') "level-seed=$Seed`nonline-mode=false`nserver-ip=127.0.0.1`nserver-port=0`nview-distance=2`nsimulation-distance=2`ndifficulty=normal`nmax-tick-time=60000`n"
}
function Find-QaPython {
 # Prefer Python 3.12, then the default launcher and PATH interpreters.
 # The resource verifier requires Pillow; never install packages implicitly.
 $candidates=@()
 foreach($launcher in @(Get-Command py.exe -CommandType Application -ErrorAction SilentlyContinue)){
  $candidates+=@{Executable=$launcher.Source; Prefix=@('-3.12')}
  $candidates+=@{Executable=$launcher.Source; Prefix=@()}
 }
 foreach($interpreter in @(Get-Command python.exe -CommandType Application -ErrorAction SilentlyContinue)){
  $candidates+=@{Executable=$interpreter.Source; Prefix=@()}
 }
 $ErrorActionPreference='Continue'
 $PSNativeCommandUseErrorActionPreference=$false
 foreach($candidate in $candidates){
  $probe=@($candidate.Prefix)+@('-c','from PIL import Image')
  & $candidate.Executable @probe *> $null
  if($LASTEXITCODE -eq 0){return $candidate}
 }
 throw 'No Python interpreter with Pillow found. Install Pillow in your existing Python environment (for example: py -3.12 -m pip install Pillow).'
}
function Invoke-QaNative {
 param([string]$Executable,[string[]]$Arguments,[string]$Stage)
 $command=Get-Command $Executable -CommandType Application -ErrorAction Stop | Select-Object -First 1
 $log=Join-Path $qaDirectory ($Stage+'-'+$Mode+'.log')
 Write-Host "START $Stage | log: $log"
 # Windows PowerShell 5.1 converts redirected native stderr into error records.
 # Keep terminating errors for PowerShell operations outside this native invocation.
 $ErrorActionPreference='Continue'
 $PSNativeCommandUseErrorActionPreference=$false
 & $command.Source @Arguments 2>&1 | Out-File -LiteralPath $log -Encoding utf8 -ErrorAction Stop
 $code=$LASTEXITCODE
 if($code -ne 0){
  Get-Content -LiteralPath $log -Tail 60 | Out-Host
  throw "$Stage failed (exit $code); see $log"
 }
 if($Stage -eq 'runtime'){Write-Host "Runtime process exited 0; checking scenario receipt"}else{Write-Host "PASS $Stage"}
}
Push-Location $qaRoot
try{
 $gradle=Join-Path $qaRoot 'gradlew.bat'
 # A skipped clean must never mean a skipped build: main may have changed
 # since the previous run. Gradle can reuse up-to-date outputs automatically.
 $buildTasks=@('clean','build')
 if($SkipBuild){
  $buildTasks=@('build')
  Write-Host 'SkipBuild: incremental build; clean omitted, source/JAR refresh retained'
 }
 $buildArguments=@('--no-daemon','--console=plain')+$buildTasks+@('--max-workers=1','-Dorg.gradle.jvmargs=-Xmx1536M -XX:ActiveProcessorCount=2')
 Invoke-QaNative -Executable $gradle -Arguments $buildArguments -Stage 'build'
 $python=Find-QaPython
 Write-Host ('Python: '+$python.Executable+' '+($python.Prefix -join ' '))
 Invoke-QaNative -Executable $python.Executable -Arguments (@($python.Prefix)+@('-X','utf8','tools/verify_current_resources.py')) -Stage 'resources'
 Get-ChildItem -LiteralPath build/libs -Filter '*.jar' | Get-FileHash -Algorithm SHA256 | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $qaDirectory ('jar-'+$Mode+'.json'))
 Invoke-QaNative -Executable $gradle -Arguments @('--no-daemon','--console=plain','-I','tools/worldgen300.gradle','runWorldgen300Server',"-Pqa300Run=$Name","-Pqa300Mode=$Mode",'--max-workers=1','-Dorg.gradle.jvmargs=-Xmx1024M -XX:ActiveProcessorCount=2') -Stage 'runtime'
 Test-QaReceipt
}finally{Pop-Location}
