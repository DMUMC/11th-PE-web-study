param([Parameter(Mandatory=$true)][string]$BaseUrl)
$ErrorActionPreference = 'Stop'
$BaseUrl = $BaseUrl.TrimEnd('/')
# PowerShell 7: responses are checked without logging passwords or access tokens.
if ($PSVersionTable.PSVersion.Major -lt 7) { throw 'Run with PowerShell 7 (pwsh).' }
function Request([string]$Method, [string]$Path, [int]$Expected, $Body = $null, [string]$Token = '') {
    $requestArgs = @{ Uri = "$BaseUrl$Path"; Method = $Method; SkipHttpErrorCheck = $true; TimeoutSec = 30 }
    if ($null -ne $Body) { $requestArgs.Body = ($Body | ConvertTo-Json -Compress); $requestArgs.ContentType = 'application/json' }
    if ($Token) { $requestArgs.Headers = @{ Authorization = "Bearer $Token" } }
    $reply = Invoke-WebRequest @requestArgs
    if ([int]$reply.StatusCode -ne $Expected) { throw "$Method $Path : expected $Expected, received $($reply.StatusCode)" }
    Write-Host "PASS $Method $Path ($Expected)"
    return ($reply.Content | ConvertFrom-Json)
}
$id = [guid]::NewGuid().ToString('N').Substring(0,12)
$email = "week10-$id@example.com"
$password = "W10!$([guid]::NewGuid().ToString('N'))"
$member = Request POST '/members' 201 @{ email=$email; password=$password; nickname="w10$id" }
$login = Request POST '/auth/login' 200 @{ email=$email; password=$password }
$token = $login.result.accessToken
if (-not $token) { throw 'Login returned no access token.' }
$null = Request GET '/members/me' 401
$null = Request GET '/members/me' 200 $null $token
$rating = Request POST '/ratings' 201 @{ movieId=550; score=5; comment='Week10 deployment check' } $token
$null = Request GET "/members/$($member.result.memberId)/ratings" 200
$null = Request POST '/favorites' 201 @{ movieId=550 } $token
$duplicate = Request POST '/favorites' 409 @{ movieId=550 } $token
if ($duplicate.code -ne 'FAVORITE409_1') { throw 'Unexpected duplicate-favorite error code.' }
$favorite = Request GET '/favorites/550' 200 $null $token
if ($favorite.result.isFavorite -ne $true) { throw 'Favorite should exist.' }
$null = Request GET '/favorites' 200 $null $token
$null = Request DELETE '/favorites/550' 200 $null $token
$favorite = Request GET '/favorites/550' 200 $null $token
if ($favorite.result.isFavorite -ne $false) { throw 'Favorite should have been removed.' }
$null = Request DELETE "/ratings/$($rating.result.ratingId)" 200 $null $token
Write-Host 'Deployment API checks passed. A unique test member remains for the submission record.'
