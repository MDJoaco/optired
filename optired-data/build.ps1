param(
	[string]$OutputPath = (Join-Path $PSScriptRoot "build\optired-datos.exe")
)

$ErrorActionPreference = "Stop"

$OutputPath = [System.IO.Path]::GetFullPath($OutputPath)
$sourceFiles = @(
	(Join-Path $PSScriptRoot "src\main.c"),
	(Join-Path $PSScriptRoot "src\util.c")
)
$outputDirectory = Split-Path -Parent $OutputPath
New-Item -ItemType Directory -Force -Path $outputDirectory | Out-Null

$clang = Get-Command clang -ErrorAction SilentlyContinue
if (-not $clang) {
	$clangPath = Join-Path $env:ProgramFiles "LLVM\bin\clang.exe"
	if (Test-Path -LiteralPath $clangPath) {
		$clang = Get-Command $clangPath
	}
}
$gcc = Get-Command gcc -ErrorAction SilentlyContinue
$cl = Get-Command cl -ErrorAction SilentlyContinue
$vswhere = Join-Path ${env:ProgramFiles(x86)} "Microsoft Visual Studio\Installer\vswhere.exe"
$vsInstallPath = $null
if (Test-Path -LiteralPath $vswhere) {
	$vsInstallPath = & $vswhere -latest -products * -requires Microsoft.VisualStudio.Component.VC.Tools.x86.x64 -property installationPath
}

Push-Location $outputDirectory
try {
	if ($clang) {
		& $clang.Source -std=c11 -O2 -Wall -Wextra $sourceFiles -o $OutputPath
	}
	elseif ($gcc) {
		& $gcc.Source -std=c11 -O2 -Wall -Wextra $sourceFiles -o $OutputPath
	}
	elseif ($cl) {
		& $cl.Source /nologo /W4 /O2 /TC $sourceFiles "/Fe:$OutputPath"
	}
	elseif ($vsInstallPath) {
		$vcVars = Join-Path $vsInstallPath "VC\Auxiliary\Build\vcvars64.bat"
		$quotedSources = ($sourceFiles | ForEach-Object { '"' + $_ + '"' }) -join ' '
		$compileCommand = 'call "' + $vcVars + '" >nul && cl /nologo /W4 /O2 /TC ' + $quotedSources + ' /Fe:"' + $OutputPath + '"'
		& $env:ComSpec /d /s /c $compileCommand
	}
	else {
		throw "No C compiler is available. Install the Visual Studio Installer component 'Desktop development with C++' (including MSVC x64/x86 build tools), or install Clang/GCC and add it to PATH."
	}
}
finally {
	Pop-Location
}

if ($LASTEXITCODE -ne 0) {
	throw "C generator compilation failed with exit code $LASTEXITCODE."
}

if (-not (Test-Path -LiteralPath $OutputPath -PathType Leaf)) {
	throw "Compiler completed without producing the expected executable: $OutputPath"
}

Write-Host "Built C data generator: $OutputPath"
