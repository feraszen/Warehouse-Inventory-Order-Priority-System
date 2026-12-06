# Run locally on Windows. No password is sent to GitHub or printed.
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$configDirectory = Join-Path $projectRoot 'config'
$configFile = Join-Path $configDirectory 'application-local.properties'
if (Test-Path $configFile) {
    Write-Host 'Local configuration already exists at config/application-local.properties.'
    Write-Host 'It has not been overwritten. Edit that file locally if needed.'
    exit 0
}
$dbUser = Read-Host 'MySQL username (Enter for root)'
if ([string]::IsNullOrWhiteSpace($dbUser)) { $dbUser = 'root' }
$dbPassword = Read-Host 'MySQL password (hidden)' -AsSecureString
# Escape each UTF-16 code unit as a Java properties Unicode escape, including
# special characters. This is encoding, not encryption; keep this file private.
function ConvertTo-PropertiesValue([string] $value) {
    $builder = New-Object System.Text.StringBuilder
    foreach ($character in $value.ToCharArray()) {
        [void]$builder.Append(('\u{0:x4}' -f [int][char]$character))
    }
    return $builder.ToString()
}
$passwordPointer = [IntPtr]::Zero
try {
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($dbPassword)
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    if ([string]::IsNullOrEmpty($plainPassword)) { throw 'Password must not be empty.' }
    $lines = @(
        '# Local credentials. Ignored by Git; never upload this file.'
        ('spring.datasource.username=' + (ConvertTo-PropertiesValue $dbUser))
        ('spring.datasource.password=' + (ConvertTo-PropertiesValue $plainPassword))
    )
    [void](New-Item -ItemType Directory -Path $configDirectory -Force)
    [IO.File]::WriteAllLines($configFile, $lines, [Text.Encoding]::ASCII)
    Write-Host 'Saved config/application-local.properties locally. Start with mvn spring-boot:run.'
} finally {
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
    $plainPassword = $null
    $dbPassword.Dispose()
}
