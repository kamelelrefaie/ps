# Problem-solving helper — run from ps/ folder
# Usage:
#   .\ps.ps1 today
#   .\ps.ps1 add https://leetcode.com/problems/two-sum/ easy 1
#   .\ps.ps1 due
#   .\ps.ps1 review lc-two-sum good
#   .\ps.ps1 test
#   .\ps.ps1 done

param(
    [Parameter(Position = 0)]
    [string]$Command = "today",

    [Parameter(Position = 1, ValueFromRemainingArguments = $true)]
    [string[]]$Rest = @()
)

Set-Location $PSScriptRoot

function Invoke-Tracker([string[]]$TrackerArgs) {
    $argString = ($TrackerArgs -join ' ')
    mvn -q exec:java "-Dexec.args=$argString"
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

switch ($Command.ToLower()) {
    "today" {
        Write-Host ""
        Write-Host "=== Your day ===" -ForegroundColor Cyan
        Write-Host 'Code here: problems/.../Solution.java'
        Write-Host ""
        Invoke-Tracker @("-stats")
        Write-Host ""
        Invoke-Tracker @("-due")
        Write-Host ""
        Write-Host 'Tip: In Cursor type /ps-day or /ps-new' -ForegroundColor DarkGray
    }
    "add" {
        if ($Rest.Count -lt 2) {
            Write-Host 'Usage: .\ps.ps1 add URL easy|medium|hard [leetcode-number]'
            exit 1
        }
        $trackerArgs = @("-add") + $Rest
        Invoke-Tracker $trackerArgs
        Invoke-Tracker @("-regen")
        Write-Host ""
        Write-Host 'Open: problems/.../Solution.java and start coding.' -ForegroundColor Green
    }
    "due" { Invoke-Tracker @("-due") }
    "stats" { Invoke-Tracker @("-stats") }
    "review" {
        if ($Rest.Count -lt 2) {
            Write-Host 'Usage: .\ps.ps1 review PROBLEM_ID again|hard|good|easy'
            exit 1
        }
        Invoke-Tracker @("-review", $Rest[0], $Rest[1])
        Invoke-Tracker @("-regen")
    }
    "test" {
        mvn -q test
        exit $LASTEXITCODE
    }
    "done" {
        mvn -q test
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
        Invoke-Tracker @("-submit")
        Write-Host 'All stats, charts, and README updated.' -ForegroundColor Green
    }
    "help" {
        Write-Host @'
Commands:
  today              Stats + review queue (start here)
  add URL DIFF       Create problem folder
  due                Problems due for review
  stats              Counts only
  review ID GRADE    Record a review (again|hard|good|easy)
  test               Run JUnit tests
  done               Test + refresh README/charts
  help               This message
'@
    }
    default {
        Write-Host "Unknown command: $Command (try: .\ps.ps1 help)"
        exit 1
    }
}
