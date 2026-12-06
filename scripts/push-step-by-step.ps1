# Pushes each local commit on the current branch to origin one tip-update at a time.
# Run from repo root after GitHub access to the remote is working:
#   powershell -ExecutionPolicy Bypass -File .\scripts\push-step-by-step.ps1

$ErrorActionPreference = "Stop"
Set-Location (Split-Path $PSScriptRoot -Parent)

$branch = git branch --show-current
if (-not $branch) { throw "Not on a branch" }

$base = "origin/main"
git fetch origin main 2>$null

$commits = git rev-list --reverse "$base..HEAD"
if (-not $commits) {
    Write-Host "Nothing to push (already up to date with $base)."
    exit 0
}

Write-Host "Pushing branch '$branch' commit-by-commit to origin..."
$i = 0
foreach ($sha in $commits) {
    $i++
    $msg = git log -1 --pretty=format:"%s" $sha
    Write-Host ""
    Write-Host "[$i] $sha  $msg"
    git push origin "${sha}:refs/heads/$branch"
}

git branch --set-upstream-to="origin/$branch" $branch 2>$null
Write-Host ""
Write-Host "Done. Branch origin/$branch now includes all commits."
Write-Host "Open a PR: https://github.com/sanchitsuvare/Web-Scrapping-Tool/compare/main...$branch"
