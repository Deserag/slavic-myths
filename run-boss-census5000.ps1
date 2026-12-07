$ErrorActionPreference='Continue'
Set-Location -LiteralPath 'C:\Users\user\Documents\new-vershion-slavian\optimization'
foreach($qaSeed in @(11,29,101,2026,22022026)){
 $qaDir="work/nether-boss-census5000-$qaSeed"
 .\gradlew.bat -PposadNativeCheck -PnetherBossCensus=true -PnetherBossCensusSize=5000 "-PposadNativeSeed=$qaSeed" "-PposadNativeDir=$qaDir" runPosadNative --no-daemon *> "nether-boss-census5000-$qaSeed.log"
 "seed=$qaSeed exit=$LASTEXITCODE" | Add-Content -LiteralPath 'nether-boss-census5000-progress.log'
}
