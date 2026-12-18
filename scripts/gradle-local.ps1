param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $GradleArguments
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$jdk = Get-ChildItem (Join-Path $projectRoot '.tools') -Directory -Filter 'jdk-17*' |
    Select-Object -First 1
if (-not $jdk) { throw 'No se encontró JDK 17 en .tools. Consulta IMPLEMENTATION_NOTES.md.' }
$env:JAVA_HOME = $jdk.FullName
$env:GRADLE_USER_HOME = Join-Path $projectRoot '.tools\gradle-home'
Push-Location $projectRoot
try {
    & '.\gradlew.bat' @GradleArguments
    $gradleExitCode = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $gradleExitCode
