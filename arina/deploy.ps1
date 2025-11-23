# deploy.ps1
# Windows 11 बाट VPS मा master.sh run गर्ने script

# VPS info
$VPS_USER = "root"
$VPS_HOST = "194.238.18.242"
$VPS_PASSWORD = "231998"
$PROJECT_DIR = "/root/springboot-docker/arina"
$REMOTE_SCRIPT = "./master.sh"

# Using Posh-SSH module (Install if not available)
if (-not (Get-Module -ListAvailable -Name Posh-SSH)) {
    Install-Module -Name Posh-SSH -Force -Scope CurrentUser
}

Import-Module Posh-SSH

# Create SSH session
$session = New-SSHSession -ComputerName $VPS_HOST -Credential (New-Object System.Management.Automation.PSCredential($VPS_USER,(ConvertTo-SecureString $VPS_PASSWORD -AsPlainText -Force))) -AcceptKey

# Go to project folder and run master.sh
Invoke-SSHCommand -SessionId $session.SessionId -Command "cd $PROJECT_DIR && $REMOTE_SCRIPT"

# Close session
Remove-SSHSession -SessionId $session.SessionId

Write-Host "Deployment finished!"
