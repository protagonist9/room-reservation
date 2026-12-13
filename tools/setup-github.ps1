<#
Creates the GitHub repository, issues and Kanban board. Run once, from the project folder:

  powershell -ExecutionPolicy Bypass -File tools\setup-github.ps1 -Visibility public `
    -Tarik user1 -Rafet user2 -Mert user3 -Sencer user4 -Ahmet user5

Run it again to continue after an error: finished steps are skipped.
When everyone accepted the invitation, run it again with -AssignOnly to set the issue owners.
Keep this file ASCII: Windows PowerShell 5.1 misreads other characters.
#>
param(
    [Parameter(Mandatory)] [string] $Tarik,
    [Parameter(Mandatory)] [string] $Rafet,
    [Parameter(Mandatory)] [string] $Mert,
    [Parameter(Mandatory)] [string] $Sencer,
    [Parameter(Mandatory)] [string] $Ahmet,
    [ValidateSet('public', 'private')] [string] $Visibility = 'private',
    [string] $RepoName = 'room-reservation',
    [datetime] $StartDate = '2026-12-14',
    [switch] $AssignOnly
)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot)
[Console]::OutputEncoding = [Text.Encoding]::UTF8

function Invoke-Gh {
    # Returns the output of gh as one string and stops on any error.
    $output = & gh @args
    if ($LASTEXITCODE -ne 0) { throw "gh $($args -join ' ') failed" }
    return ($output -join "`n")
}
function Send-Json([string] $Method, [string] $Path, $Body) {
    # JSON goes through a file because PowerShell 5.1 breaks quotes in arguments.
    $file = [IO.Path]::GetTempFileName()
    try {
        [IO.File]::WriteAllText($file, ($Body | ConvertTo-Json -Depth 10))
        return Invoke-Gh api -X $Method $Path --input $file
    } finally { Remove-Item $file }
}

if (-not (Get-Command gh -ErrorAction SilentlyContinue)) { throw 'Install the GitHub CLI first: winget install --id GitHub.cli -e' }
$owner = Invoke-Gh api user --jq .login
$repo = "$owner/$RepoName"
$items = [IO.File]::ReadAllText("$PWD\team\work-items.json") | ConvertFrom-Json
# Compare by first letters, so the dotless i in one name does not matter.
$logins = @{ Raf = $Rafet; Tar = $Tarik; Mer = $Mert; Sen = $Sencer; Ahm = $Ahmet }

if ($AssignOnly) {
    foreach ($item in $items) {
        $login = $logins[$item.owner.Substring(0, 3)]
        Invoke-Gh issue edit $item.number --repo $repo --add-assignee $login | Out-Null
        Write-Host "$($item.id) -> $login"
    }
    return
}

Write-Host "1/7 Repository $repo ($Visibility)"
$repos = @((Invoke-Gh repo list $owner --limit 1000 --json name --jq '.[].name') -split "`n")
if ($repos -notcontains $RepoName) {
    Invoke-Gh repo create $repo "--$Visibility" --source . --remote origin --push | Out-Null
}
Invoke-Gh repo edit $repo --enable-squash-merge=false --enable-rebase-merge=false --enable-merge-commit --delete-branch-on-merge | Out-Null

Write-Host '2/7 Invitations'
foreach ($login in $logins.Values) {
    if ($login -ne $owner) { Invoke-Gh api -X PUT "repos/$repo/collaborators/$login" -f permission=push | Out-Null }
}

Write-Host '3/7 Labels and milestones'
Invoke-Gh label create blocked --repo $repo --color B60205 --description 'Waiting for something, see the comment' --force | Out-Null
Invoke-Gh label create ai-assisted --repo $repo --color 5319E7 --description 'See docs/ai-assistance.md' --force | Out-Null
$milestones = @((Invoke-Gh api "repos/$repo/milestones?state=all" --jq '.[].title') -split "`n")
foreach ($week in 1..3) {
    if ($milestones -notcontains "Week $week") {
        $due = $StartDate.AddDays(7 * $week - 1).ToString('yyyy-MM-dd') + 'T20:00:00Z'
        Send-Json POST "repos/$repo/milestones" @{ title = "Week $week"; due_on = $due } | Out-Null
    }
}

Write-Host '4/7 Issues'
$last = [int](Invoke-Gh issue list --repo $repo --state all --limit 100 --json number --jq 'map(.number) | max // 0')
foreach ($item in $items) {
    if ($item.number -le $last) { continue }
    $url = Invoke-Gh issue create --repo $repo --title $item.title --body-file $item.body --milestone "Week $($item.week)" --label ai-assisted
    # Branch names and "Closes #n" rely on issue 1 being SRL-01, and so on.
    if (-not $url.Trim().EndsWith("/$($item.number)")) { throw "Expected issue number $($item.number) but got $url" }
    Write-Host "  $url"
}

Write-Host '5/7 Kanban board'
$title = 'Room Reservation Kanban'
$projects = (Invoke-Gh project list --owner '@me' --limit 100 --format json | ConvertFrom-Json).projects
$project = $projects | Where-Object { $_.title -eq $title } | Select-Object -First 1
if (-not $project) {
    $project = Invoke-Gh project create --owner '@me' --title $title --format json | ConvertFrom-Json
}
# Outside the if, so a second run repairs a missing link. Here gh needs the real name, not @me.
Invoke-Gh project link $project.number --owner $owner --repo $repo | Out-Null
function Get-StatusField {
    $fields = (Invoke-Gh project field-list $project.number --owner '@me' --format json | ConvertFrom-Json).fields
    return $fields | Where-Object { $_.name -eq 'Status' }
}
$status = Get-StatusField
if (-not ($status.options | Where-Object { $_.name -eq 'Backlog' })) {
    $options = @(
        @{ name = 'Backlog'; color = 'GRAY'; description = 'Has acceptance criteria' }
        @{ name = 'Todo'; color = 'BLUE'; description = 'Limit 5. Can be started now' }
        @{ name = 'In Progress'; color = 'YELLOW'; description = 'Limit 3. One per person, tests are written here' }
        @{ name = 'Review'; color = 'ORANGE'; description = 'Limit 3. Another member reads the pull request' }
        @{ name = 'Testing'; color = 'PURPLE'; description = 'Limit 2. Acceptance criteria are checked by hand' }
        @{ name = 'Done'; color = 'GREEN'; description = 'Merged and meets the Definition of Done' }
    )
    $query = 'mutation($field: ID!, $options: [ProjectV2SingleSelectFieldOptionInput!]) { updateProjectV2Field(input: {fieldId: $field, singleSelectOptions: $options}) { clientMutationId } }'
    Send-Json POST graphql @{ query = $query; variables = @{ field = $status.id; options = $options } } | Out-Null
    $status = Get-StatusField
    # Show the first view as a board instead of a table.
    $query = 'query($id: ID!) { node(id: $id) { ... on ProjectV2 { views(first: 1) { nodes { id } } } } }'
    $view = (Send-Json POST graphql @{ query = $query; variables = @{ id = $project.id } } | ConvertFrom-Json).data.node.views.nodes[0].id
    $query = 'mutation($id: ID!) { updateProjectV2View(input: {viewId: $id, name: "Kanban", layout: BOARD_LAYOUT}) { clientMutationId } }'
    Send-Json POST graphql @{ query = $query; variables = @{ id = $view } } | Out-Null
}

Write-Host '6/7 Issues on the board'
$placed = @((Invoke-Gh project item-list $project.number --owner '@me' --limit 200 --format json | ConvertFrom-Json).items | ForEach-Object { $_.content.number })
foreach ($item in $items) {
    if ($placed -contains $item.number) { continue }
    $card = Invoke-Gh project item-add $project.number --owner '@me' --url "https://github.com/$repo/issues/$($item.number)" --format json | ConvertFrom-Json
    $column = if ($item.week -eq 1) { 'Todo' } else { 'Backlog' }
    $option = $status.options | Where-Object { $_.name -eq $column }
    Invoke-Gh project item-edit --id $card.id --project-id $project.id --field-id $status.id --single-select-option-id $option.id | Out-Null
}

Write-Host '7/7 Protection of main'
$rule = @{
    name = 'Protect main'; target = 'branch'; enforcement = 'active'
    conditions = @{ ref_name = @{ include = @('~DEFAULT_BRANCH'); exclude = @() } }
    rules = @(
        @{ type = 'deletion' }
        @{ type = 'non_fast_forward' }
        @{ type = 'pull_request'; parameters = @{
            required_approving_review_count = 1; dismiss_stale_reviews_on_push = $true
            require_code_owner_review = $false; require_last_push_approval = $false
            required_review_thread_resolution = $true } }
        @{ type = 'required_status_checks'; parameters = @{
            strict_required_status_checks_policy = $false
            required_status_checks = @(@{ context = 'build' }) } }
    )
}
try {
    $rules = @((Invoke-Gh api "repos/$repo/rulesets" --jq '.[].name') -split "`n")
    if ($rules -notcontains 'Protect main') { Send-Json POST "repos/$repo/rulesets" $rule | Out-Null }
} catch {
    Write-Warning 'GitHub refused the rule. Free accounts can protect main only in public repositories. Follow the same rule by agreement and write that down in docs/kanban.md.'
}

Write-Host ''
Write-Host "Repository: https://github.com/$repo"
Write-Host "Board:      $($project.url)"
Write-Host 'By hand, because GitHub has no API for it:'
Write-Host '  1. In each column menu choose Set limit: Todo 5, In Progress 3, Review 3, Testing 2.'
Write-Host '  2. In the project settings under Manage access, invite the team and the instructor.'
Write-Host 'When everyone accepted the invitation, run this script again with -AssignOnly.'
