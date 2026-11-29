param(
    [string]$Jdk = 'C:\Program Files\Java\jdk-21',
    [Parameter(ValueFromRemainingArguments=$true)][string[]]$MavenArgs = @('clean','verify')
)
$ErrorActionPreference='Stop'
if(!(Test-Path -LiteralPath (Join-Path $Jdk 'bin\java.exe'))){throw "Khong tim thay JDK 21 tai $Jdk"}
$env:JAVA_HOME=$Jdk
$mavenCommand=Get-Command mvn.cmd -ErrorAction SilentlyContinue
if($mavenCommand){
    $maven=$mavenCommand.Source
}else{
    $tools=Join-Path $env:LOCALAPPDATA 'ClassicLiving\tools'
    $maven=Join-Path $tools 'apache-maven-3.9.11\bin\mvn.cmd'
    if(!(Test-Path -LiteralPath $maven)){
        New-Item -ItemType Directory -Force -Path $tools | Out-Null
        $zip=Join-Path $tools 'apache-maven-3.9.11-bin.zip'
        $url='https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.11/apache-maven-3.9.11-bin.zip'
        Invoke-WebRequest -UseBasicParsing $url -OutFile $zip
        $checksum=(Invoke-WebRequest -UseBasicParsing ($url+'.sha512')).Content.Trim()
        if((Get-FileHash -LiteralPath $zip -Algorithm SHA512).Hash -ine $checksum){throw 'Maven checksum khong trung.'}
        Expand-Archive -LiteralPath $zip -DestinationPath $tools -Force
    }
}
Push-Location -LiteralPath $PSScriptRoot
try{
    & $maven @MavenArgs
    if($LASTEXITCODE -ne 0){throw 'Maven build that bai.'}
}finally{Pop-Location}
