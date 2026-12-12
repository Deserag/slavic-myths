param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
$storageRoot = Split-Path $PSScriptRoot -Parent
Push-Location $storageRoot
try {
    if (!$JavaHome) { throw 'Set JAVA_HOME to a Java 21 JDK, or pass -JavaHome.' }
    $storageJavac = Join-Path $JavaHome 'bin/javac.exe'
    $storageJava = Join-Path $JavaHome 'bin/java.exe'
    $storageOutput = Join-Path $storageRoot 'build/storage-overhaul'
    $storageDependencies = Join-Path $storageOutput 'dependencies'
    New-Item -ItemType Directory -Force -Path $storageDependencies | Out-Null
    $storageProperties = Get-Content gradle.properties | Where-Object { $_ -match '^\w+=' } | ConvertFrom-StringData
    $storageNeoVersion = ($storageProperties | Where-Object { $_.ContainsKey('neo_version') })['neo_version']
    $storageCuriosVersion = ($storageProperties | Where-Object { $_.ContainsKey('curios_version') })['curios_version']
    $storageJeiVersion = ($storageProperties | Where-Object { $_.ContainsKey('jei_version') })['jei_version']
    $storageGame = Join-Path $storageRoot "build/moddev/artifacts/neoforge-$storageNeoVersion.jar"
    if (!(Test-Path -LiteralPath $storageGame)) { throw 'Prepared NeoForge development artifacts are required.' }
    $storageCache = Join-Path $env:USERPROFILE '.gradle/caches/modules-2/files-2.1'
    $storagePaths = @(Get-Content build/moddev/clientLegacyClasspath.txt | Where-Object {
        $_ -like '*.jar' -and (Test-Path -LiteralPath $_)
    })
    foreach ($storageGroup in @('net.neoforged', 'net.neoforged.fancymodloader',
            'top.theillusivec4.curios', 'maven.modrinth', 'mezz.jei')) {
        $storagePaths += @(Get-ChildItem (Join-Path $storageCache $storageGroup) -Recurse -Filter *.jar -File |
            Where-Object { $_.Name -match 'neoforge.*universal|loader|earlydisplay|xaeros-minimap-Q1tuMQBB' -or
                $_.Name -eq "curios-neoforge-$storageCuriosVersion.jar" -or
                $_.Name -eq "jei-1.21.1-neoforge-$storageJeiVersion.jar" } | Select-Object -ExpandProperty FullName)
    }
    $storageLocalPaths = @()
    $storageIndex = 0
    foreach ($storagePath in ($storagePaths | Select-Object -Unique)) {
        $storageLocal = Join-Path $storageDependencies ($storageIndex.ToString('D3') + '-' + [IO.Path]::GetFileName($storagePath))
        Copy-Item -LiteralPath $storagePath -Destination $storageLocal
        $storageLocalPaths += $storageLocal
        $storageIndex++
    }
    $storageClasspath = (@($storageGame) + $storageLocalPaths) -join ';'
    $storageClasses = Join-Path $storageOutput 'verified-classes'
    $storageArguments = @('-encoding', 'UTF-8', '--release', '21', '-proc:none', '-sourcepath', '""',
        '-classpath', ('"' + $storageClasspath.Replace('\', '/') + '"'),
        '-d', ('"' + $storageClasses.Replace('\', '/') + '"'))
    $storageArguments += @(Get-ChildItem src/main/java,tools/storage-overhaul-tests -Recurse -Filter *.java -File |
        ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' })
    $storageArgumentFile = Join-Path $storageOutput 'verified-javac.args'
    [IO.File]::WriteAllLines($storageArgumentFile, $storageArguments, [Text.UTF8Encoding]::new($false))
    & $storageJavac -J-Xmx2G ('@' + $storageArgumentFile)
    if ($LASTEXITCODE -ne 0) { throw 'Full Java source compilation failed.' }
    & $storageJava -cp ($storageClasses + ';' + $storageClasspath) org.slavicmyths.systems.storage.StorageOperationsOffline
    if ($LASTEXITCODE -ne 0) { throw 'Storage operations regression failed.' }
    & python tools/verify_storage_overhaul.py
    if ($LASTEXITCODE -ne 0) { throw 'Storage resource verification failed.' }
    & git diff --check
    if ($LASTEXITCODE -ne 0) { throw 'Git diff whitespace check failed.' }
    Write-Output 'PASS: full Java 21 source compilation and storage offline checks. Gradle/JAR/runtime acceptance is separate.'
} finally {
    Pop-Location
}
