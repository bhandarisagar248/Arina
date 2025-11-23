# viewlog.ps1
# Windows बाट VPS मा viewlog.sh run गर्ने script

# VPS info
$VPS_USER = "sc"
$VPS_HOST = "194.238.18.242"
$VPS_PASSWORD = "231998"
$PROJECT_DIR = "/root/springboot-docker/arina"
$REMOTE_SCRIPT = "./viewlog.sh"

# Using Posh-SSH module (Install if not available)
if (-not (Get-Module -ListAvailable -Name Posh-SSH)) {
    Install-Module -Name Posh-SSH -Force -Scope CurrentUser
}

Import-Module Posh-SSH

# Create SSH session
$session = New-SSHSession -ComputerName $VPS_HOST -Credential (New-Object System.Management.Automation.PSCredential($VPS_USER,(ConvertTo-SecureString $VPS_PASSWORD -AsPlainText -Force))) -AcceptKey

# Go to project folder and run viewlog.sh
Invoke-SSHCommand -SessionId $session.SessionId -Command "cd $PROJECT_DIR && $REMOTE_SCRIPT"

# Keep session open to follow logs (optional)
# To exit manually, just close PowerShell

# Close session if you want after a while
# Remove-SSHSession -SessionId $session.SessionId

Write-Host "View log command executed!"
