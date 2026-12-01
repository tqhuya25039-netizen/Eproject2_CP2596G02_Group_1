[CmdletBinding()]
param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$MavenPath,
    [string]$WixBin,
    [switch]$AppImageOnly,
    [switch]$Offline
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$appName = 'NinhKieuPharma'
$setupLauncher = 'Ninh Kieu Pharma - Database Setup'
$mainClass = 'vn.ninhkieupharma.pharmacy.WindowsLauncher'

if ($env:OS -ne 'Windows_NT') {
    throw 'Build this package on Windows with an x64 JDK.'
}
if (-not $JavaHome) {
    $jpackageCommand = Get-Command jpackage.exe -CommandType Application -ErrorAction SilentlyContinue |
        Select-Object -First 1
    if ($jpackageCommand) {
        $JavaHome = Split-Path -Parent (Split-Path -Parent $jpackageCommand.Source)
    }
}
if (-not $JavaHome) {
    throw 'Set JAVA_HOME or pass -JavaHome with the path to a Windows x64 JDK (21 or newer).'
}
$JavaHome = (Resolve-Path -LiteralPath $JavaHome).ProviderPath
$jpackage = Join-Path $JavaHome 'bin/jpackage.exe'
$javaRelease = Join-Path $JavaHome 'release'
if (-not (Test-Path -LiteralPath $jpackage -PathType Leaf) -or
    -not (Test-Path -LiteralPath $javaRelease -PathType Leaf)) {
    throw 'The selected JDK is missing jpackage or the release file.'
}
$jdkInfo = Get-Content -LiteralPath $javaRelease -Raw
$versionMatch = [regex]::Match($jdkInfo, '(?m)^JAVA_VERSION="(\d+)')
if (-not $versionMatch.Success -or [int]$versionMatch.Groups[1].Value -lt 21 -or
    $jdkInfo -notmatch '(?m)^OS_ARCH="(x86_64|amd64)"') {
    throw 'The selected JDK must be Java 21 or newer for Windows x64.'
}

if (-not $MavenPath) {
    $MavenPath = (Get-Command mvn.cmd -CommandType Application -ErrorAction SilentlyContinue |
        Select-Object -First 1).Source
}
if (-not $MavenPath -and $env:MAVEN_HOME) {
    $candidate = Join-Path $env:MAVEN_HOME 'bin/mvn.cmd'
    if (Test-Path -LiteralPath $candidate -PathType Leaf) {
        $MavenPath = $candidate
    }
}
if (-not $MavenPath -and $env:ProgramFiles) {
    $candidatePattern = Join-Path $env:ProgramFiles 'NetBeans*/netbeans/java/maven/bin/mvn.cmd'
    $MavenPath = (Get-Item -Path $candidatePattern -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1).FullName
}
if (-not $MavenPath -or -not (Test-Path -LiteralPath $MavenPath -PathType Leaf)) {
    throw 'Maven was not found. Add it to PATH, set MAVEN_HOME, or pass -MavenPath.'
}
$MavenPath = (Resolve-Path -LiteralPath $MavenPath).ProviderPath

if ($WixBin) {
    $WixBin = (Resolve-Path -LiteralPath $WixBin).ProviderPath
    if (-not (Test-Path -LiteralPath (Join-Path $WixBin 'candle.exe') -PathType Leaf) -or
        -not (Test-Path -LiteralPath (Join-Path $WixBin 'light.exe') -PathType Leaf)) {
        throw '-WixBin must point to a WiX 3 directory with candle.exe and light.exe.'
    }
}

[xml]$pom = Get-Content -LiteralPath (Join-Path $projectRoot 'pom.xml') -Raw
$appVersion = [string]$pom.project.version
if ($appVersion -cnotmatch '^\d+\.\d+\.\d+$') {
    throw 'Windows package versions use three numeric parts. Update the Maven project version.'
}
$appJar = "$($pom.project.artifactId)-$appVersion.jar"
$outputRoot = Join-Path $projectRoot 'build'
$stageName = '.build-' + [Guid]::NewGuid().ToString('N')
$stage = Join-Path $outputRoot $stageName
$stagedJars = Join-Path $stage 'input'
$release = Join-Path $stage 'release'
$appImage = Join-Path $release $appName
$installerOutput = Join-Path $stage 'installer'
$targetLabel = "$appName-$appVersion-x64"
$releasePath = Join-Path $outputRoot ("$targetLabel-" + (Get-Date -Format 'yyyyMMdd-HHmmssfff'))
$previousJavaHome = $env:JAVA_HOME
$previousPath = $env:PATH

Push-Location -LiteralPath $projectRoot
try {
    $env:JAVA_HOME = $JavaHome
    if ($WixBin) {
        $env:PATH = "$WixBin;$previousPath"
    }

    [IO.Directory]::CreateDirectory($stagedJars) | Out-Null
    [IO.Directory]::CreateDirectory($release) | Out-Null

    $mavenArguments = @('-B', '-Dmaven.test.skip=true')
    if ($Offline) {
        $mavenArguments += '-o'
    }
    $mavenArguments += @('package', 'org.apache.maven.plugins:maven-dependency-plugin:3.7.0:copy-dependencies',
        '-DincludeScope=runtime', "-DoutputDirectory=$stagedJars")
    & $MavenPath @mavenArguments
    if ($LASTEXITCODE -ne 0) {
        throw 'Maven could not build the application and copy its runtime dependencies.'
    }

    Copy-Item -LiteralPath (Join-Path $projectRoot "target/$appJar") -Destination $stagedJars
    $jarEntries = & (Join-Path $JavaHome 'bin/jar.exe') tf (Join-Path $stagedJars $appJar)
    if ($LASTEXITCODE -ne 0 -or "$($mainClass.Replace('.', '/')).class" -cnotin $jarEntries) {
        throw 'The application JAR does not contain the Windows launcher.'
    }
    if (-not (Get-ChildItem -LiteralPath $stagedJars -Filter 'javafx-graphics-*-win.jar') -or
        -not (Get-ChildItem -LiteralPath $stagedJars -Filter 'mysql-connector-j-*.jar')) {
        throw 'The Windows JavaFX native libraries or MySQL JDBC driver are missing.'
    }

    $pngPath = Join-Path $projectRoot 'src/main/resources/vn/ninhkieupharma/pharmacy/images/ninh-kieu-pharma-icon-capsule.png'
    $iconPath = Join-Path $stage 'ninh-kieu-pharma.ico'
    $png = [IO.File]::ReadAllBytes($pngPath)
    if (([BitConverter]::ToString($png, 16, 8)) -ne '00-00-01-00-00-00-01-00') {
        throw 'The application icon must be a 256 by 256 PNG.'
    }
    # A Windows ICO entry can store the PNG directly. The width and height bytes encode 256 as zero.
    $writer = [IO.BinaryWriter]::new([IO.File]::Create($iconPath))
    try {
        $writer.Write([byte[]]@(0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 32, 0))
        $writer.Write([uint32]$png.Length)
        $writer.Write([uint32]22)
        $writer.Write($png)
    } finally {
        $writer.Dispose()
    }

    $setupProperties = Join-Path $stage 'database-setup.properties'
    [IO.File]::WriteAllLines($setupProperties, @('arguments=--setup', 'win-menu=true', 'win-shortcut=false'))
    $modules = 'java.desktop,java.management,java.naming,java.net.http,java.scripting,java.sql,jdk.crypto.ec,jdk.crypto.mscapi,jdk.localedata,jdk.unsupported,jdk.zipfs'
    $imageArguments = @('--type', 'app-image', '--name', $appName, '--app-version', $appVersion,
        '--vendor', 'Ninh Kieu Pharma', '--description', 'Ninh Kieu Pharma pharmacy management',
        '--icon', $iconPath, '--input', $stagedJars, '--dest', $release, '--main-jar', $appJar,
        '--main-class', $mainClass, '--add-modules', $modules, '--add-launcher', "$setupLauncher=$setupProperties")
    & $jpackage @imageArguments
    if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath (Join-Path $appImage "$appName.exe") -PathType Leaf)) {
        throw 'jpackage could not create the Windows application image.'
    }

    if (-not $AppImageOnly) {
        [IO.Directory]::CreateDirectory($installerOutput) | Out-Null
        $installerArguments = @('--type', 'exe', '--app-image', $appImage, '--name', $appName,
            '--app-version', $appVersion, '--dest', $installerOutput, '--icon', $iconPath,
            '--vendor', 'Ninh Kieu Pharma', '--description', 'Ninh Kieu Pharma pharmacy management',
            '--win-per-user-install', '--win-dir-chooser', '--win-menu', '--win-menu-group', 'Ninh Kieu Pharma',
            '--win-shortcut', '--win-upgrade-uuid', '8879254c-94d6-43ec-9d72-b77bf1dc0f16')
        & $jpackage @installerArguments
        $installer = Join-Path $installerOutput "$appName-$appVersion.exe"
        if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath $installer -PathType Leaf)) {
            throw 'jpackage could not create the installer. For JDK 21 or 22, use WiX 3 with -WixBin or add it to PATH.'
        }
        Move-Item -LiteralPath $installer -Destination (Join-Path $release "$appName-Setup-$appVersion-x64.exe")
    }

    Copy-Item -LiteralPath (Join-Path $projectRoot 'README.md') -Destination (Join-Path $release 'README.md')
    Move-Item -LiteralPath $release -Destination $releasePath
    Write-Output "Windows package: $releasePath"
} finally {
    Pop-Location
    $env:JAVA_HOME = $previousJavaHome
    $env:PATH = $previousPath

    $normalizedStage = [IO.Path]::GetFullPath($stage)
    $normalizedRoot = [IO.Path]::GetFullPath($outputRoot) + [IO.Path]::DirectorySeparatorChar
    if ($normalizedStage.StartsWith($normalizedRoot, [StringComparison]::OrdinalIgnoreCase) -and
        $stageName -cmatch '^\.build-[a-f0-9]{32}$' -and (Test-Path -LiteralPath $normalizedStage)) {
        Remove-Item -LiteralPath $normalizedStage -Recurse -Force
    }
}
