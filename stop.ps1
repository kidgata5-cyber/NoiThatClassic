$ErrorActionPreference='Stop'
$pidFile=Join-Path $PSScriptRoot 'runtime\process.id'
if(!(Test-Path -LiteralPath $pidFile)){Write-Output 'Khong co phien Tomcat do project khoi dong.';return}
$processId=[int](Get-Content -LiteralPath $pidFile)
$proc=Get-CimInstance Win32_Process -Filter "ProcessId=$processId" -ErrorAction SilentlyContinue
if($proc){
    $instance=[BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes($PSScriptRoot.ToLowerInvariant()))).Replace('-','').Substring(0,16)
    if($proc.Name -notin @('java.exe','javaw.exe') -or !$proc.CommandLine.Contains("-Dclassic.instance=$instance") -or !$proc.CommandLine.Contains('org.apache.catalina.startup.Bootstrap')){
        throw 'PID thuoc tien trinh khac. Hay kiem tra tab Servers.'
    }
    Stop-Process -Id $processId
}
Remove-Item -LiteralPath $pidFile
Write-Output 'Da dung Tomcat cua project.'
