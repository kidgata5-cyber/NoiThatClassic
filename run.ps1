param(
    [string]$Tomcat='D:\apache-tomcat-10.1.54',
    [string]$Jdk='C:\Program Files\Java\jdk-21',
    [ValidateRange(1024,65535)][int]$Port=8080
)
$ErrorActionPreference='Stop'
if(Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue){
    throw "Cong $Port dang duoc su dung. Dung Tomcat cu hoac chay: .\run.ps1 -Port 8085"
}
if(!(Test-Path -LiteralPath (Join-Path $Tomcat 'bin\bootstrap.jar'))){throw 'Kiem tra duong dan Tomcat 10.1.'}
& (Join-Path $PSScriptRoot 'build.ps1') -Jdk $Jdk
$runtime=Join-Path $PSScriptRoot 'runtime'
New-Item -ItemType Directory -Force -Path $runtime | Out-Null
$running=Join-Path $runtime 'process.id'
if(Test-Path -LiteralPath $running){
    $oldId=[int](Get-Content -LiteralPath $running)
    $old=Get-Process -Id $oldId -ErrorAction SilentlyContinue
    if($old){throw 'Ung dung dang chay. Dung stop.ps1 truoc khi chay lai.'}
}
foreach($folder in @('conf','logs','temp','work','webapps')){
    New-Item -ItemType Directory -Force -Path (Join-Path $runtime $folder) | Out-Null
}
Copy-Item -Path (Join-Path $Tomcat 'conf\*') -Destination (Join-Path $runtime 'conf') -Recurse -Force
$server=Join-Path $runtime 'conf\server.xml'
[xml]$xml=Get-Content -LiteralPath $server -Raw
$xml.Server.SetAttribute('port','-1')
$connector=$xml.Server.Service.Connector | Where-Object {$_.protocol -eq 'HTTP/1.1'} | Select-Object -First 1
$connector.SetAttribute('port',[string]$Port)
$connector.SetAttribute('address','127.0.0.1')
$xml.Save($server)
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'target\NoiThatClassic.war') -Destination (Join-Path $runtime 'webapps\NoiThatClassic.war') -Force
$classpath=(Join-Path $Tomcat 'bin\bootstrap.jar')+';'+(Join-Path $Tomcat 'bin\tomcat-juli.jar')
$config=Join-Path $PSScriptRoot 'config\local.properties'
$instance=[BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes($PSScriptRoot.ToLowerInvariant()))).Replace('-','').Substring(0,16)
$args=@("-Dcatalina.home=`"$Tomcat`"","-Dcatalina.base=.",'-Djava.io.tmpdir=./temp',"-Dclassic.instance=$instance")
if(Test-Path -LiteralPath $config){$args+='-Dclassic.config=../config/local.properties'}
$args+=@('-cp',"`"$classpath`"",'org.apache.catalina.startup.Bootstrap','start')
$proc=Start-Process -FilePath (Join-Path $Jdk 'bin\java.exe') -ArgumentList $args -WindowStyle Hidden -PassThru -WorkingDirectory $runtime -RedirectStandardOutput (Join-Path $runtime 'logs\console.log') -RedirectStandardError (Join-Path $runtime 'logs\error.log')
$proc.Id | Set-Content -LiteralPath $running
$url="http://localhost:$Port/NoiThatClassic/"
for($attempt=0;$attempt -lt 30;$attempt++){
    try{
        $response=Invoke-WebRequest -UseBasicParsing $url -TimeoutSec 3
        if($response.StatusCode -eq 200){Write-Output "Website: $url";return}
    }catch{
        if($proc.HasExited){throw 'Tomcat dung. Xem runtime\logs\error.log.'}
    }
    Start-Sleep -Seconds 1
}
throw 'Tomcat chua san sang. Xem runtime\logs\error.log.'
