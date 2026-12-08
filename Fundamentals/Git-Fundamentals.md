# Git Fundamentals: Practical Notes with Examples

Git is a distributed version control system. It tracks snapshots of your code, lets you move between versions, compare changes, and collaborate safely with other developers.

This guide is written for **Git Bash**. All examples follow a single realistic project — a team building a web app — so every section connects to the ones around it.

---

## Table of Contents

1. [Basic Mental Model](#1-basic-mental-model)
2. [Daily Git Workflow](#2-daily-git-workflow)
3. [Git Status](#3-git-status)
4. [Staging and Commit](#4-staging-and-commit)
5. [Git Diff](#5-git-diff)
6. [Remote Repository and Push](#6-remote-repository-and-push)
7. [Clone a Repository](#7-clone-a-repository)
8. [Branches](#8-branches)
9. [Merge](#9-merge)
10. [Rebase](#10-rebase)
11. [Merge Conflicts](#11-merge-conflicts)
12. [Stash](#12-stash)
13. [Remove Files](#13-remove-files)
14. [Tags](#14-tags)
15. [Time Travel: Restore, Revert, Reset](#15-time-travel-restore-revert-reset)
16. [Fork and Pull Request](#16-fork-and-pull-request)
17. [Cherry-Pick](#17-cherry-pick)
18. [Quick Reference](#18-quick-reference)
19. [Best Practices](#19-best-practices)

---

## 1. Basic Mental Model

Think of Git as managing four places. Every Git command moves your work between them.

```
+------------------+     git add      +------------------+     git commit   +-------------------+     git push     +-------------------+
|                  | ---------------> |                  | ---------------> |                   | ---------------> |                   |
|  Working         |                  |  Staging Area    |                  |  Local Repository |                  |  Remote Repository|
|  Directory       | <--------------- |  (Index)         |                  |  (.git folder)    | <--------------- |  (GitHub etc.)    |
|  (your files)    |   git restore    |                  |                  |                   |   git pull/fetch |                   |
+------------------+                  +------------------+                  +-------------------+                  +-------------------+
```

What each place means:

- **Working Directory** — the files you are editing right now on disk.
- **Staging Area** — changes you have selected and prepared for the next commit.
- **Local Repository** — the full commit history stored in the hidden `.git` folder on your machine.
- **Remote Repository** — the shared copy on a server such as GitHub or GitLab.

A concrete example — say you are fixing a bug in `auth.js`:

```bash
# You edit auth.js in your editor
# Working directory now has a modified file

git add auth.js
# auth.js moves into the staging area

git commit -m "Fix null check in token validation"
# A snapshot is saved to your local repository

git push origin feature/auth-fix
# That snapshot is sent to GitHub
```

The staging area might feel unnecessary at first, but it lets you commit only part of your changes — for example, you edited three files but only one is ready. You stage that one and leave the others for the next commit.

---

## 2. Daily Git Workflow

**Scenario:** You are joining the team's web app project. Today you need to build the user profile page.

The healthy habit is: always start from updated `main`, branch off it, do your work, commit in small steps, push.

```bash
# Step 1: Make sure you are on main and up to date
git checkout main
git pull origin main

# Step 2: Create a dedicated branch for this task
git checkout -b feature/user-profile

# Step 3: Do the work
# ... edit UserProfile.jsx, add styles, etc.

# Step 4: Review what you changed before committing
git status
git diff

# Step 5: Stage and commit
git add UserProfile.jsx profile.css
git commit -m "Add user profile page with avatar and bio section"

# Step 6: Push your branch so teammates can see it
git push -u origin feature/user-profile
```

**Why this flow matters:**

- Starting from updated `main` means your branch does not drift far from the team's codebase.
- Working on a branch keeps `main` clean and stable.
- Small commits make it easy to understand history and revert a specific change if needed.
- Pushing the branch opens the door for a Pull Request and code review.

```
main: ----A----B----C
                    \
feature/user-profile: D----E----F
                      ^
                      your commits
```
---


![Basic Required Git Workflows](../Java%20-%20Springboot/Reference%20Images/image.png)


---

## 3. Git Status

`git status` is the first command to run when you are unsure what Git is doing. It shows your branch name and the state of every changed file.

```bash
git status
git status -s     # short format, useful for a quick glance
```

**Common states and what they mean:**

| State | What it means |
|---|---|
| `Untracked` | Git sees the file but has never been asked to track it |
| `Modified` | A tracked file was edited but not yet staged |
| `Staged` | The change is in the staging area, ready to be committed |
| `Working tree clean` | No pending changes — everything is committed |

**Scenario:** You edited `UserProfile.jsx` and created a new `avatar.js` file but have not staged anything yet.

```bash
git status
# On branch feature/user-profile
# Changes not staged for commit:
#   modified:   UserProfile.jsx
# Untracked files:
#   avatar.js
```

```bash
git add UserProfile.jsx
git status
# On branch feature/user-profile
# Changes to be committed:
#   modified:   UserProfile.jsx       <- staged
# Untracked files:
#   avatar.js                         <- still not tracked
```

The short format is handy when you have many files:

```bash
git status -s
#  M UserProfile.jsx    <- M in second column = modified, not staged
# M  auth.js            <- M in first column = staged
# ?? avatar.js          <- ?? = untracked
```

Run `git status` before and after every `git add`. It is the fastest way to confirm you are staging what you intend.

---

## 4. Staging and Commit

**Scenario:** You finished the user profile page. You changed `UserProfile.jsx`, `profile.css`, and `api/users.js`. These are three separate concerns — UI, styles, and API — so you want to commit them as three separate commits with clear messages.

### Stage Changes Selectively

```bash
# Stage only the UI component
git add UserProfile.jsx
git commit -m "Add user profile layout and avatar display"

# Stage only the styles
git add profile.css
git commit -m "Add profile page responsive styles"

# Stage only the API layer
git add api/users.js
git commit -m "Add getUser and updateUser endpoints"
```

This produces three focused commits in history instead of one vague "did all the profile stuff" commit.

### Staging Commands

```bash
# Stage one file
git add UserProfile.jsx

# Stage multiple files at once
git add UserProfile.jsx profile.css

# Stage everything changed in the current directory
git add .

# Stage all tracked changes including deletions (no new files)
git add -u

# Stage interactively — choose specific line ranges within a file
git add -p
# Prompts: Stage this hunk? [y = yes, n = no, s = split, q = quit]
```

### Commit Commands

```bash
git commit -m "Add user profile layout and avatar display"
```

Good commit messages:

```bash
# Good — says what and where
git commit -m "Fix null check in token validation"
git commit -m "Add user profile page with avatar and bio section"
git commit -m "Remove deprecated login endpoint"

# Bad — vague, useless in history
git commit -m "fix"
git commit -m "changes"
git commit -m "wip"
```

### Commit Without Staging (Already Tracked Files Only)

```bash
# Stages and commits all tracked modified files in one step
git commit -a -m "Update profile CSS margin values"
```

This only works for files Git already tracks. New files always need `git add` first.

### Amend the Last Commit

You committed the profile component but forgot to include the loading spinner. Instead of making a new commit for a tiny addition:

```bash
# Add the forgotten file
git add LoadingSpinner.jsx

# Amend — add it to the previous commit without a new commit
git commit --amend --no-edit

# Or amend and also rewrite the message
git commit --amend -m "Add user profile page with avatar, bio, and loading state"
```

> Only amend commits that are still local. If you already pushed the commit, amending rewrites its hash — the remote and local will diverge and you will need `git push --force-with-lease`. Never amend commits on shared branches like `main`.

---

## 5. Git Diff

`git diff` shows exactly what changed line by line. It is the tool you use to review your own work before committing.

**Reading the output:**

```
- removed line shown in red with a minus sign
+ added line shown in green with a plus sign
  unchanged context line (no prefix)
```

### The Three Most Common Diff Checks

```bash
# 1. What changed in my working directory that I have NOT staged yet?
git diff

# 2. What is staged and WILL go into the next commit?
git diff --staged

# 3. What changed between the last commit and the one before it?
git diff HEAD~1 HEAD
```

**Scenario:** You edited `UserProfile.jsx` and staged it. Now you edit `profile.css` but have not staged it.

```bash
git diff              # shows the profile.css changes (unstaged)
git diff --staged     # shows the UserProfile.jsx changes (staged, going into next commit)
```

This lets you confirm: "the staged content looks right, the unstaged content I will handle in the next commit."

### Other Useful Diff Commands

```bash
# Diff a specific file only
git diff profile.css

# Show only which files changed, not the line details
git diff --name-only

# Summary: how many lines added/removed per file
git diff --stat

# Compare your feature branch against main
git diff main feature/user-profile

# Compare two specific commits by hash
git diff a3f9c2d b1e4d3c

# Highlight changed words inline instead of whole lines (easier to read for small edits)
git diff --word-diff
```

### Practical Pre-Commit Habit

```bash
# Before every commit, run these three in order:
git status           # see which files are involved
git diff             # review unstaged changes
git diff --staged    # review staged changes — this is what will be committed
git commit -m "..."  # only now commit
```

---

## 6. Remote Repository and Push

A **remote** is the copy of your repository on a server. The default name for it is `origin`. Changes you commit locally do not reach your teammates until you push.

### Publishing a Brand New Project

You have built the first version of the app locally. Now you want to put it on GitHub.

```bash
# 1. Initialize Git in the project folder
cd my-web-app
git init

# 2. Stage and commit everything
git add .
git commit -m "Initial commit — base project structure"

# 3. Connect to a remote you created on GitHub (create it on GitHub first, empty)
git remote add origin https://github.com/yourname/my-web-app.git

# 4. Rename the default branch to main if it was created as master
git branch -M main

# 5. Push and set the upstream tracking link
git push -u origin main
# -u means: "from now on, git push and git pull on this branch default to origin/main"
```

After the `-u` is set once, all future pushes on this branch just need:

```bash
git push
```

### Push a Feature Branch

```bash
# After working on feature/user-profile:
git push -u origin feature/user-profile

# Output includes a GitHub link to open a Pull Request directly
# > remote: Create a pull request for 'feature/user-profile' on GitHub
```

### Managing Remotes

```bash
git remote -v                            # see all remotes and their URLs
git remote show origin                   # detailed info about origin
git remote set-url origin <new-url>      # change the URL (e.g. after a repo rename)
git remote add upstream <url>            # add a second remote (used with forks)
git remote remove origin                 # remove a remote link
```

### Force Push

After rebasing or amending, your local history and the remote history will differ. Git will reject a normal push. You need to force push.

```bash
# Safer — checks that nobody pushed after your last fetch before overwriting
git push --force-with-lease origin feature/user-profile

# Dangerous — overwrites the remote branch no matter what
git push --force
```

Always prefer `--force-with-lease`. The only time `--force` is acceptable is on a branch that is entirely yours and you are certain nobody else has touched it.

> Never force push to `main`, `develop`, or any shared team branch. You will overwrite other people's commits.

### Pull Before Push

```bash
# If the remote has changes you don't have locally, pull first
git pull origin main
git push origin main
```

---

## 7. Clone a Repository

Cloning downloads a repository — all files, all branches, all commit history — to your local machine.

**Scenario:** You are joining the team mid-project. The repository already exists on GitHub. You need to set it up locally.

```bash
# Clone into a folder named after the repo
git clone https://github.com/team/my-web-app.git

# Navigate into it
cd my-web-app

# The remote is automatically set to 'origin'
git remote -v
# origin  https://github.com/team/my-web-app.git (fetch)
# origin  https://github.com/team/my-web-app.git (push)
```

### See What Branches Exist

```bash
git branch       # local branches only
git branch -r    # remote branches only
git branch -a    # all branches
```

### Switch to a Remote Branch

```bash
# This creates a local tracking branch automatically
git checkout develop
# Branch 'develop' set up to track remote branch 'develop' from 'origin'.
```

### Clone Options

```bash
# Clone into a custom folder name
git clone https://github.com/team/my-web-app.git local-app

# Clone only a specific branch (still downloads full history of that branch)
git clone -b develop https://github.com/team/my-web-app.git

# Shallow clone — only the latest snapshot, no history (faster for large repos)
git clone --depth 1 https://github.com/team/my-web-app.git
```

### First Steps After Cloning

```bash
git clone https://github.com/team/my-web-app.git
cd my-web-app

# Check which branch you are on
git branch

# Pull the latest just in case
git pull origin main

# Create your own branch and start working
git checkout -b feature/notifications
```

---

## 8. Branches

A branch is an independent line of development. While you work on `feature/user-profile`, a teammate can simultaneously work on `feature/notifications` without either of you affecting the other or breaking `main`.

```
main:                  A----B----C
                             \
feature/user-profile:         D----E----F
                        \
feature/notifications:   G----H
```

### Create and Switch

```bash
# Create a branch and switch to it immediately
git checkout -b feature/user-profile

# Newer syntax (Git 2.23+)
git switch -c feature/user-profile

# Create from a specific commit or tag (not from current HEAD)
git checkout -b hotfix/token-crash v2.3.1
```

### List Branches

```bash
git branch           # local branches
git branch -r        # remote branches
git branch -a        # all branches
git branch -v        # each branch with its latest commit
git branch --merged  # branches already merged into current branch
git branch --no-merged  # branches not yet merged
```

### Switch Between Branches

```bash
git checkout main
git checkout feature/user-profile

# Switch back to the previous branch (like cd -)
git checkout -
```

### Delete a Branch

```bash
# Safe delete — Git refuses if the branch has unmerged commits
git branch -d feature/user-profile

# Force delete — discards unmerged commits permanently
git branch -D feature/abandoned-experiment

# Delete the remote branch
git push origin --delete feature/user-profile
```

### Prune Stale Remote References

When a remote branch is deleted on GitHub (e.g. after a PR is merged), your local Git still holds a reference to it. Prune removes those stale references.

```bash
git fetch --prune
# or
git fetch -p
```

### Branch Naming Conventions

```bash
feature/user-profile       # new functionality
bugfix/login-null-crash    # non-urgent bug fix
hotfix/payment-outage      # urgent production fix
refactor/auth-module       # code cleanup
docs/api-reference         # documentation only
```

### Practical Full Workflow

```bash
# Start from latest main
git checkout main
git pull origin main

# Create feature branch
git checkout -b feature/user-profile

# Work and commit
git add UserProfile.jsx
git commit -m "Add user profile layout"

git add profile.css
git commit -m "Add profile responsive styles"

# Push the branch
git push -u origin feature/user-profile

# Now open a Pull Request on GitHub
```

---

## 9. Merge

Merge brings the work from one branch into another. The most common case: your feature branch is done and you merge it into `main`.

### Merge Strategies

| Strategy | When it happens | What you get |
|---|---|---|
| Fast-forward | `main` has no new commits since the branch was created | Pointer moves forward — no merge commit, linear history |
| Three-way merge | Both branches have new commits since they diverged | A merge commit with two parents |
| Squash merge | Manually chosen | All feature commits collapsed into one commit on main |
| No-fast-forward | Manually forced | A merge commit even when fast-forward was possible |

### Fast-Forward Merge

```
Before:
main:           A----B
                      \
feature/login:         C----D

After git merge feature/login:
main:           A----B----C----D   (pointer just moved — no merge commit)
```

```bash
git checkout main
git pull origin main     # make sure main is up to date before merging
git merge feature/login
git push origin main
```

### Three-Way Merge

```
Before:
main:           A----B----E        (E is a new commit on main)
                      \
feature/login:         C----D

After git merge feature/login:
main:           A----B----E----M   (M is the merge commit)
                      \        /
feature/login:         C----D
```

```bash
git checkout main
git pull origin main
git merge feature/login
# Git opens an editor for the merge commit message — save and close
git push origin main
```

### Squash Merge

All the commits on your feature branch get compressed into a single, clean commit on main. Useful when your feature branch has messy WIP commits.

```bash
git checkout main
git merge --squash feature/login
# Changes are staged but NOT committed — you write the final message yourself
git commit -m "Add login page with form validation and error handling"
git push origin main
```

### No-Fast-Forward (Always Create a Merge Commit)

```bash
git merge --no-ff feature/login -m "Merge feature/login into main"
```

Use this when your team wants every feature integration explicitly visible in history, even if fast-forward was possible.

### Abort a Merge

```bash
git merge --abort
# Restores your branch to exactly where it was before the merge started
```

### Practical Merge Workflow

```bash
# 1. Feature is done on feature/user-profile
# 2. Switch to main and update it
git checkout main
git pull origin main

# 3. Merge the feature branch
git merge feature/user-profile
# If conflicts arise, see section 11

# 4. Push main
git push origin main

# 5. Delete the merged branch
git branch -d feature/user-profile
git push origin --delete feature/user-profile

# 6. View the history to confirm
git log --oneline --graph -10
```

---

## 10. Rebase

Rebase moves your branch commits so they appear to have been made on top of the latest state of another branch. The result is a clean, linear history with no merge commits.

### What Rebase Does

```
Before:
main:           A----B----C----E    (E is a new commit added while you worked)
                      \
feature/login:         D----F       (branched off at B, two commits ahead)

After: git checkout feature/login && git rebase main
main:           A----B----C----E
                                \
feature/login:                   D'----F'   (D and F replayed on top of E, new hashes)
```

Git takes each of your commits off the branch, fast-forwards to the latest `main`, then replays your commits one at a time on top. The content is the same, but the commit hashes change — which is why you need to force push afterward.

### When to Use Rebase

- Updating your feature branch with changes that landed on `main` while you were working
- Cleaning up your local commit history before opening a Pull Request
- Keeping history linear on projects that prefer no merge commits

**When NOT to rebase:** on branches shared with other people. Rewriting shared history forces everyone else to reconcile their local copy.

### Rebase Onto Main

```bash
# Step 1: Fetch latest from remote
git fetch origin

# Step 2: Switch to your feature branch
git checkout feature/login

# Step 3: Rebase onto latest main
git rebase origin/main
# Git replays your commits on top of origin/main one by one

# Step 4: Force push because history was rewritten
git push --force-with-lease origin feature/login
```

> The force push is required because rebase rewrites commit hashes. The remote branch and your local branch now have different history, so a normal push is rejected.

### Interactive Rebase — Clean Up Before a PR

You worked on `feature/user-profile` and ended up with five commits:

```
e5f1a2b Fix typo in avatar component
d4e0b1a WIP checkpoint
c3d9a0f Add loading spinner
b2c8f9e Add avatar upload
a1b7e8d Add user profile layout
```

The two WIP/typo commits are noise. Before opening a PR, squash them into meaningful commits:

```bash
git rebase -i HEAD~5
```

An editor opens:

```
pick a1b7e8d Add user profile layout
pick b2c8f9e Add avatar upload
pick c3d9a0f Add loading spinner
pick d4e0b1a WIP checkpoint
pick e5f1a2b Fix typo in avatar component
```

Change it to:

```
pick a1b7e8d Add user profile layout
squash b2c8f9e Add avatar upload
squash c3d9a0f Add loading spinner
fixup d4e0b1a WIP checkpoint
fixup e5f1a2b Fix typo in avatar component
```

Save and close. Git opens a second editor to write the final combined commit message. Save that too.

Result:

```
x9y8z7w Add user profile layout with avatar upload and loading state
a1b7e8d Add user profile layout
```

Two clean commits instead of five messy ones.

| Action | Effect |
|---|---|
| `pick` | Keep commit exactly as is |
| `reword` | Keep commit but edit the message |
| `edit` | Pause here to amend the commit itself |
| `squash` | Combine with the commit above, keep both messages |
| `fixup` | Combine with the commit above, discard this message |
| `drop` | Delete this commit entirely |

```bash
# After interactive rebase, force push to update remote
git push --force-with-lease origin feature/user-profile
```

### Rebase Conflicts

If any replayed commit conflicts with the state of main, Git pauses and asks you to resolve it before continuing.

```bash
git rebase origin/main
# CONFLICT (content): Merge conflict in UserProfile.jsx
# error: could not apply b2c8f9e... Add avatar upload

# 1. Open the file and resolve the conflict markers
# 2. Stage the resolved file
git add UserProfile.jsx

# 3. Continue replaying the remaining commits
git rebase --continue

# If a conflict is too messy and you want to start over
git rebase --abort
```

---

## 11. Merge Conflicts

A conflict happens when two branches changed the same lines of the same file and Git cannot decide which version to keep. It marks the file and asks you to resolve it manually.

**Scenario:** You are on `feature/user-profile` and changed the `init()` function in `app.js`. Meanwhile, your teammate merged `feature/notifications` into `main` and also changed the same `init()` function. Now you try to merge main into your branch and a conflict appears.

### What the Conflict Markers Look Like

```
function init() {
<<<<<<< HEAD
  setupUserProfile();
=======
  setupNotifications();
>>>>>>> main
}
```

- Everything between `<<<<<<< HEAD` and `=======` is what your current branch has.
- Everything between `=======` and `>>>>>>>` is what is coming in from the other branch.
- You must edit the file to remove the markers and keep the correct final version.

### Resolving a Merge Conflict Step by Step

```bash
# 1. Start the merge
git checkout feature/user-profile
git merge main
# CONFLICT (content): Merge conflict in app.js
# Automatic merge failed; fix conflicts and then commit the result.

# 2. See which files have conflicts
git status
# both modified:   app.js

# 3. Open the file in your editor and resolve it
# Both features should run — keep both lines:
# function init() {
#   setupUserProfile();
#   setupNotifications();
# }

# 4. Stage the resolved file
git add app.js

# 5. Confirm there are no remaining conflicts
git status
# All conflicts fixed but you are still merging.

# 6. Complete the merge commit
git commit -m "Merge main — integrate notification setup into init"

# 7. Push the updated branch
git push origin feature/user-profile
```

### Resolving a Rebase Conflict

The resolution is the same, but you use `git rebase --continue` instead of `git commit`:

```bash
git rebase origin/main
# CONFLICT in app.js

# Resolve the file
git add app.js

# Continue — Git will replay the next commit
git rebase --continue
# Repeat if more conflicts appear in subsequent commits

# To abandon the rebase completely
git rebase --abort
```

### Abort a Merge or Rebase

```bash
git merge --abort    # go back to before the merge started
git rebase --abort   # go back to before the rebase started
```

Both commands restore your branch to exactly the state it was in before you started.

### Preventing Conflicts

The best way to reduce conflicts is to keep your branch close to `main`. Rebase or merge `main` into your branch regularly rather than letting it drift for weeks.

```bash
# While working on feature/user-profile, pull in main changes regularly
git fetch origin
git rebase origin/main
git push --force-with-lease origin feature/user-profile
```

---

## 12. Stash

Stash saves your uncommitted changes to a temporary shelf and cleans your working directory — without making a commit. You can restore the saved changes at any time.

**Scenario:** You are halfway through building the user profile page on `feature/user-profile`. Your manager Slack-messages you: "The login page is broken in production — can you drop everything and fix it?"

Your profile work is not ready to commit. But you cannot switch branches with uncommitted changes that might interfere. This is exactly what stash is for.

### Step 1 — Stash Your Current Work

```bash
# You are on feature/user-profile, mid-way through changes
git status
# modified:   UserProfile.jsx
# Untracked:  avatar.js    <- new file, not yet staged

# Stash tracked changes AND untracked new files
git stash push -u -m "WIP: user profile avatar section"

# Verify the working directory is clean
git status
# nothing to commit, working tree clean
```

### Step 2 — Switch to the Urgent Fix

```bash
# Switch to main and create a hotfix branch
git checkout main
git pull origin main
git checkout -b hotfix/login-broken

# Fix the bug
# ... edit auth.js ...

git add auth.js
git commit -m "Fix broken redirect in login flow"
git push -u origin hotfix/login-broken

# Merge the fix into main
git checkout main
git merge hotfix/login-broken
git push origin main

# Clean up the hotfix branch
git branch -d hotfix/login-broken
git push origin --delete hotfix/login-broken
```

### Step 3 — Return and Restore

```bash
# Switch back to your feature branch
git checkout feature/user-profile

# See what you stashed
git stash list
# stash@{0}: On feature/user-profile: WIP: user profile avatar section

# Restore and remove the stash
git stash pop
# Your working directory is back exactly as you left it

git status
# modified:   UserProfile.jsx
# Untracked:  avatar.js
```

You pick up exactly where you stopped.

### All Stash Commands

```bash
# Stash tracked changes only
git stash

# Stash tracked AND untracked new files
git stash -u

# Stash with a descriptive label
git stash push -m "WIP: avatar upload section"

# See all stashes
git stash list
# stash@{0}: On feature/user-profile: WIP: avatar upload section
# stash@{1}: On feature/notifications: WIP: email preferences

# Inspect what a stash contains
git stash show              # summary
git stash show -p           # full diff
git stash show -p stash@{1} # a specific stash

# Apply the most recent stash and remove it from the list
git stash pop

# Apply but keep the stash in the list (useful if you want to apply to multiple branches)
git stash apply
git stash apply stash@{1}   # apply a specific one

# Create a branch from a stash (if the work grew into something more substantial)
git stash branch feature/avatar-work stash@{0}

# Delete stashes
git stash drop stash@{0}    # delete a specific one
git stash clear              # delete all stashes
```

---

## 13. Remove Files

### Remove a File From the Disk and Git Tracking

```bash
git rm old-helper.js
git commit -m "Remove deprecated helper module"
```

`git rm` deletes the file from disk and stages the deletion. A plain `rm old-helper.js` deletes from disk but leaves the deletion unstaged — you would then need `git add -u` to stage it.

### Remove a File From Git Tracking but Keep It Locally

**Scenario:** Your teammate accidentally committed a `.env` file containing database credentials to the shared repo. You need to stop tracking it without deleting the file (the app still needs it to run locally).

```bash
# Remove from Git tracking — file stays on disk
git rm --cached .env

# Commit the removal
git commit -m "Stop tracking .env — contains credentials"

# Prevent it from being added again
echo ".env" >> .gitignore
git add .gitignore
git commit -m "Add .env to .gitignore"

# Push to remote
git push origin main
```

> The credentials are still visible in older commits in history. To erase them from all history, use `git filter-repo` (advanced tool, beyond this guide). Rotate the credentials immediately after a mistake like this.

### Remove a File From the Entire Git History

**Scenario:** A file containing credentials was committed and pushed to GitHub. `git rm --cached` followed by a normal commit stops tracking the file in the latest version, but the old commits still contain it. To remove the file from the repository's reachable history, you must **rewrite history**.

> **Security first:** Rotate or revoke the exposed credential immediately. History cleanup does not make a leaked password safe again. Also, coordinate with anyone using the repository: rewriting a shared branch changes commit hashes and requires collaborators to resynchronize.

#### Before Rewriting History

```bash
# 1. Make sure there are no uncommitted changes
git status

# 2. Keep a backup outside the repository (do not push it)
# For example, create a bundle in the parent directory:
git bundle create ../repository-before-cleanup.bundle --all

# 3. Confirm the file's history
git log --all --oneline -- path/to/secret-file
```

The examples below remove `Assignments/EmployeeManagementSystem/src/main/resources/db.properties`. Run them from the repository root and replace the path with the exact path of your sensitive file.

#### Method 1 — git-filter-repo (Recommended)

`git-filter-repo` is the modern, recommended tool for rewriting repository history. It is generally faster and safer than `git filter-branch`, and provides clearer safeguards.

Install `git-filter-repo` first using its official installation instructions. Then run:

```bash
# Remove this path from every rewritten commit
git filter-repo --path Assignments/EmployeeManagementSystem/src/main/resources/db.properties --invert-paths
```

- `--path` selects the path to remove.
- `--invert-paths` means keep everything except that path.
- The command rewrites affected commits, so their hashes change.

**Important:** `git-filter-repo` may remove the `origin` remote as a safety measure. Check it afterwards:

```bash
git remote -v

# If origin is missing, add it again
git remote add origin https://github.com/yourname/repository.git
```

Verify the result and update the remote branch:

```bash
# No output means the path is absent from the reachable history checked
git log --all --oneline -- path/to/secret-file

# Check that the file is not in the latest tree
git ls-tree -r HEAD --name-only

# Rewrite the remote branch (coordinate first if it is shared)
git push --force-with-lease origin main
```

If the repository has other branches or tags containing the file, make sure those refs are included in the rewrite and update the corresponding remote refs too. Removing the file from only `main` does not clean other branches or tags.

#### Method 2 — git-filter-branch (Legacy Alternative)

`git filter-branch` is built into Git, so it can be used when `git-filter-repo` is unavailable. However, it is deprecated and has known pitfalls; prefer `git-filter-repo` for new work.

```bash
# Rewrite main, removing the path from each commit
git filter-branch --force --index-filter 'git rm --cached --ignore-unmatch path/to/secret-file' --prune-empty --tag-name-filter cat -- main
```

What the options mean:

- `--force` allows the rewrite to run when filter-branch backup refs already exist.
- `--index-filter` changes each commit's index without checking out every file.
- `git rm --cached --ignore-unmatch` removes the path from the commit while leaving your working copy alone.
- `--prune-empty` removes commits that become empty after the file is removed.
- `--tag-name-filter cat` keeps tag names while updating tags that point to rewritten commits.
- `-- main` limits this example to the `main` branch.

`filter-branch` keeps backup refs under `refs/original/`. After verifying the rewritten branch, remove those refs and expire old reflog entries so the old commits can be pruned:

```bash
# Remove filter-branch's backup refs
git for-each-ref --format="%(refname)" refs/original/ | while read ref; do
    git update-ref -d "$ref"
done

# Remove old reflog entries and prune unreachable objects
git reflog expire --expire=now --all
git gc --prune=now

# Update GitHub with the rewritten branch
git push --force-with-lease origin main
```

If you created a local backup branch or tag inside the repository, it still points to the old history. Remove that reference after you are certain you no longer need it; otherwise, `git log --all` may still find the old file. Keep any backup bundle outside the repository and never push it.

#### Final Verification

```bash
# Check all locally reachable branches and tags
git log --all --oneline -- path/to/secret-file

# Fetch the remote's updated refs, then check again
git fetch --prune origin
git log --all --oneline -- path/to/secret-file
```

No output means the path is absent from the history reachable through the refs checked. Also inspect the repository on the hosting service. Old clones, forks, cached views, or other refs may still retain the original commit, so credential rotation remains essential.

> **Remember:** `git rm --cached` removes a file from the current tracked tree. `git-filter-repo` or `git filter-branch` rewrites history to remove it from earlier commits. Rewriting history changes commit hashes and normally requires a coordinated force push.


### Remove a Directory

```bash
git rm -r old-components/
git commit -m "Remove old-components directory — replaced by new design system"
```

### Restore a Deleted File Before Committing

```bash
# You ran rm UserProfile.jsx by accident
git restore UserProfile.jsx
# File is back exactly as it was
```

---

## 14. Tags

Tags are permanent labels attached to a specific commit. Unlike branch names (which move with each new commit), a tag always points to the exact same commit forever.

```
commit history:   A----B----C----D----E
                            |
                          v1.0.0   <- this tag always points to C
```

### Types of Tags

| Type | Description | When to use |
|---|---|---|
| Lightweight | Just a pointer, no extra metadata | Quick local markers |
| Annotated | Full object: author, date, message | Official releases — always prefer this |

### Create Tags

```bash
# Annotated tag — preferred for releases
git tag -a v1.0.0 -m "Release v1.0.0 — initial public launch"

# Annotated tag on a past commit
git tag -a v0.9.0 a3f9c2d -m "Beta release before launch"

# Lightweight tag
git tag v1.0.0

# List all tags
git tag
git tag -l "v1.*"   # filter by pattern

# View full tag details
git show v1.0.0
```

### Push Tags to Remote

Tags are not pushed automatically. You must push them explicitly.

```bash
# Push a specific tag
git push origin v1.0.0

# Push all local tags at once
git push origin --tags
```

### Delete Tags

```bash
# Delete locally
git tag -d v1.0.0

# Delete from remote
git push origin --delete v1.0.0
```

### Practical Release and Hotfix Workflow

**Scenario:** The user profile feature is complete, reviewed, and ready to ship as version 1.1.0.

```bash
# 1. Tag the release on main
git checkout main
git pull origin main
git tag -a v1.1.0 -m "Release v1.1.0 — user profile page"

# 2. Push commits and tag together
git push origin main --tags

# 3. A bug is reported in v1.1.0 the next day
# Checkout the tagged state and create a hotfix branch from it
git checkout -b hotfix/v1.1.1 v1.1.0

# 4. Fix the bug
git add UserProfile.jsx
git commit -m "Fix avatar image not loading on slow connections"

# 5. Tag the hotfix
git tag -a v1.1.1 -m "Hotfix v1.1.1 — fix avatar loading issue"

# 6. Push the hotfix branch and tag
git push -u origin hotfix/v1.1.1
git push origin v1.1.1

# 7. Merge back to main
git checkout main
git merge hotfix/v1.1.1
git push origin main

# 8. Clean up
git branch -d hotfix/v1.1.1
git push origin --delete hotfix/v1.1.1
```

---

## 15. Time Travel: Restore, Revert, Reset

Git stores every snapshot. You can navigate backward to inspect old code, find when a bug was introduced, recover deleted files, or undo commits.

### View History

```bash
git log                          # full log
git log --oneline                # one commit per line
git log --oneline --graph --all  # visualize all branches
git log --oneline -- UserProfile.jsx  # history of one file
git log --author="Pranav"        # filter by author
git show a3f9c2d                 # see the full diff of one commit
git blame UserProfile.jsx        # see who last changed each line
```

### Restore a File

Restore a file to its last committed state (discard local edits):

```bash
git restore UserProfile.jsx
```

Restore a file from a specific past commit:

```bash
git restore --source a3f9c2d UserProfile.jsx
# The old version is now in your working directory, unstaged
git add UserProfile.jsx
git commit -m "Restore UserProfile to state from a3f9c2d"
```

### Recover a Deleted File

**Scenario:** A teammate deleted `UserProfile.jsx` three commits ago and merged it. You need it back.

```bash
# Find which commit deleted it
git log --oneline --diff-filter=D -- UserProfile.jsx
# d4e0b1a Remove user profile (deprecated)   <- this commit deleted it

# The commit before that one (d4e0b1a~1) still has the file
git restore --source d4e0b1a~1 UserProfile.jsx

# Commit the recovery
git add UserProfile.jsx
git commit -m "Restore UserProfile.jsx — needed for new profile redesign"
```

### Revert — Safe Undo for Shared Branches

`git revert` creates a new commit that undoes the changes of a previous commit. The original commit stays in history. This is the right tool when the commit is already on a shared branch.

**Scenario:** Commit `d4e0b1a` introduced a broken avatar upload that made it to `main`. You need to undo it without rewriting history.

```bash
git checkout main
git revert d4e0b1a
# Git opens an editor for the revert commit message — save and close
git push origin main
```

The history now looks like:

```
A----B----d4e0b1a(broken upload)----C----D----R(revert of d4e0b1a)
```

Everyone on the team can pull this normally. No force push needed.

### Reset — Rewrite Local History

`git reset` moves the branch pointer backward. Only use this on local commits you have not pushed yet.

| Mode | Staged changes | Working directory | Use case |
|---|---|---|---|
| `--soft` | Kept staged | Kept | Undo commit, leave everything ready to recommit |
| `--mixed` (default) | Unstaged | Kept | Undo commit and unstage, keep file changes to review |
| `--hard` | Discarded | Discarded | Completely throw away the last commit and all its changes |

**Scenario:** You committed half-finished code by mistake on your local feature branch.

```bash
# Option A — keep changes but undo the commit
git reset --soft HEAD~1
# Now the changes are staged, the commit is gone
# Fix or add more, then commit properly

# Option B — keep changes as unstaged
git reset --mixed HEAD~1
# Changes are in the working directory, nothing staged
# Review what you have before staging again

# Option C — discard everything completely (IRREVERSIBLE)
git reset --hard HEAD~1
```

If you already pushed and need to reset, you must force push after:

```bash
git reset --soft HEAD~1
git push --force-with-lease origin feature/user-profile
```

### Find When a Bug Was Introduced — git bisect

**Scenario:** The profile page worked in v1.0.0 but is broken now. You have 30 commits in between and no idea which one caused it.

```bash
# Start bisect
git bisect start

# Mark the current state as bad (bug exists)
git bisect bad

# Mark a known good commit (bug did not exist here)
git bisect good v1.0.0

# Git checks out a commit halfway between — test it
# If the bug is present:
git bisect bad

# If the bug is absent:
git bisect good

# Keep going — Git narrows down by binary search
# Eventually Git tells you exactly which commit introduced the bug

# End the session and return to your original branch
git bisect reset
```

### Revert vs Reset — Which to Use

| Situation | Use |
|---|---|
| Commit is on a shared branch (main, develop) | `git revert` |
| Commit is local and not yet pushed | `git reset` |
| You want to undo but keep the history visible | `git revert` |
| You want to undo and completely erase | `git reset --hard` |

---

## 16. Fork and Pull Request

A **fork** is your personal copy of someone else's repository on GitHub. It is the standard way to contribute to a project where you are not a team member with write access.

```
Original repo (upstream)
        |
        | You click "Fork" on GitHub
        v
Your GitHub copy (origin)
        |
        | git clone
        v
Your local machine
```

### Set Up a Fork

```bash
# 1. Fork on GitHub (click the Fork button on the repo page)

# 2. Clone YOUR fork
git clone https://github.com/yourname/my-web-app.git
cd my-web-app

# 3. Add the original repo as a second remote named 'upstream'
git remote add upstream https://github.com/team/my-web-app.git

# 4. Verify both remotes
git remote -v
# origin    https://github.com/yourname/my-web-app.git (fetch)
# origin    https://github.com/yourname/my-web-app.git (push)
# upstream  https://github.com/team/my-web-app.git (fetch)
# upstream  https://github.com/team/my-web-app.git (push)
```

### Keep Your Fork Synced With Upstream

The original repo keeps receiving commits while you work. Sync regularly to avoid large divergence.

```bash
git fetch upstream
git checkout main
git merge upstream/main
git push origin main
```

### Contribute: Create a Feature Branch

```bash
# Always branch from an up-to-date main
git checkout main
git fetch upstream
git merge upstream/main

git checkout -b feature/add-dark-mode

# Work and commit
git add dark-mode.css
git commit -m "Add dark mode stylesheet with OS preference detection"

# Push to YOUR fork, not upstream
git push -u origin feature/add-dark-mode
```

### Pull Request Lifecycle

```
Push branch to your fork
         |
         | On GitHub: "Compare & pull request"
         v
Open Pull Request:
  - Base: upstream/main
  - Compare: yourname/feature/add-dark-mode
  - Title + Description
         |
         | Reviewer reads the diff, leaves comments
         v
Address feedback:
  git add dark-mode.css
  git commit -m "Add system preference fallback per review"
  git push   <- PR updates automatically, no new PR needed
         |
         | Reviewer approves
         v
Maintainer merges PR on GitHub
         |
         v
After merge: sync your fork and clean up
  git checkout main
  git fetch upstream
  git merge upstream/main
  git push origin main
  git branch -d feature/add-dark-mode
  git push origin --delete feature/add-dark-mode
```

---

## 17. Cherry-Pick

Cherry-pick copies one specific commit from another branch and applies it as a new commit on your current branch — without merging the entire branch.

```
feature/login: A----B----C(bug fix)----D----E

main:          X----Y----Z
                           \
After cherry-pick C:        Z----C'   (C' is the same fix, new hash)
```

**Scenario:** Your team has a `develop` branch with three features in progress. One of those features (`feature/login`) included a critical security fix that patches a vulnerability. That security fix is just one commit. `main` needs that fix immediately — but `develop` itself is not ready to ship, and neither are the other features.

```bash
# Step 1: Find the exact commit hash of the security fix on feature/login
git log --oneline feature/login
# e5f1a2b Refactor form validation
# d4e0b1a Fix XSS vulnerability in login input   <- this one
# c3d9a0f Add remember-me checkbox

# Step 2: Switch to main and apply only that one commit
git checkout main
git pull origin main
git cherry-pick d4e0b1a

# Output:
# [main f9a1c3e] Fix XSS vulnerability in login input
#  1 file changed, 4 insertions(+), 1 deletion(-)

# Step 3: Push to production
git push origin main
```

The fix is now on `main` without pulling in any of the other unfinished work from `develop` or `feature/login`.

### Apply the Same Fix to Multiple Branches

Say the same vulnerability also exists in a `release/v2.x` branch that is still being maintained:

```bash
git checkout release/v2.x
git cherry-pick d4e0b1a
git push origin release/v2.x
```

One cherry-pick command per target branch.

### Cherry-Pick Multiple Commits

```bash
# Apply several specific commits individually
git cherry-pick d4e0b1a c3d9a0f e5f1a2b

# Apply a range (includes both endpoints)
git cherry-pick d4e0b1a^..e5f1a2b
```

### Cherry-Pick Without Auto-Committing

```bash
# Apply the changes but do not commit yet — lets you review or modify first
git cherry-pick -n d4e0b1a
git status
git diff --staged

# Then commit manually with a custom message
git commit -m "Apply XSS fix from feature/login — adapted for v2.x context"
```

### Cherry-Pick with a Conflict

```bash
git cherry-pick d4e0b1a
# CONFLICT (content): Merge conflict in auth.js

# Resolve the conflict in the file
git add auth.js

# Continue the cherry-pick
git cherry-pick --continue

# Or abort and go back to where you started
git cherry-pick --abort
```

### Cherry-Pick vs Merge

| When to use cherry-pick | When to use merge |
|---|---|
| You need one specific commit, not the whole branch | The entire branch is ready and should be integrated |
| Applying a fix to multiple target branches | Combining full features |
| The branch has unfinished work around the commit you need | Both branches are clean and complete |

---

## 18. Quick Reference

| Task | Command |
|---|---|
| Check state | `git status` |
| Stage file | `git add file.js` |
| Stage all | `git add .` |
| Unstage | `git restore --staged file.js` |
| Commit | `git commit -m "message"` |
| Commit tracked without staging | `git commit -a -m "message"` |
| Amend last commit | `git commit --amend --no-edit` |
| View unstaged diff | `git diff` |
| View staged diff | `git diff --staged` |
| Clone repo | `git clone <url>` |
| Add remote | `git remote add origin <url>` |
| Push first time | `git push -u origin <branch>` |
| Push after upstream set | `git push` |
| Force push safely | `git push --force-with-lease` |
| Create branch | `git checkout -b <branch>` |
| Switch branch | `git checkout <branch>` |
| Pull latest | `git pull origin main` |
| Merge branch | `git merge <branch>` |
| Rebase onto main | `git rebase origin/main` |
| Interactive rebase | `git rebase -i HEAD~N` |
| Continue rebase | `git rebase --continue` |
| Abort rebase | `git rebase --abort` |
| Stash with untracked | `git stash -u` |
| Stash with label | `git stash push -m "label"` |
| Apply and drop stash | `git stash pop` |
| View stashes | `git stash list` |
| Remove file from Git | `git rm file.js` |
| Stop tracking file | `git rm --cached file.js` |
| Create tag | `git tag -a v1.0.0 -m "message"` |
| Push tag | `git push origin v1.0.0` |
| View history | `git log --oneline --graph` |
| Show one commit | `git show <hash>` |
| Blame | `git blame file.js` |
| Restore file to last commit | `git restore file.js` |
| Revert a commit | `git revert <hash>` |
| Soft reset | `git reset --soft HEAD~1` |
| Hard reset | `git reset --hard HEAD~1` |
| Prune stale branches | `git fetch --prune` |
| Cherry-pick commit | `git cherry-pick <hash>` |

---

## 19. Best Practices

1. **Run `git status` often.** When you are unsure what is staged, what is modified, or which branch you are on — check. It costs nothing and prevents many mistakes.

2. **Always pull before you branch.** `git pull origin main` before `git checkout -b feature/x` ensures you start from the latest codebase, not a stale snapshot.

3. **One branch per task.** Do not reuse an old feature branch for a new task. Create a fresh one. Branches are cheap.

4. **Commit one logical change at a time.** A commit should be explainable in a single clear sentence. If your message needs "and" in it, consider splitting it into two commits.

5. **Write commit messages that explain the what and why, not the how.** The diff already shows the how. "Fix null crash when user has no avatar" is useful. "Edit UserProfile.jsx line 42" is not.

6. **Review before committing.** Run `git diff --staged` before every `git commit`. Make sure you are committing exactly what you intended.

7. **Never commit secrets.** No `.env`, no API keys, no passwords. Add sensitive files to `.gitignore` before your first commit. If you do commit a secret by accident, rotate the credential immediately — removing the file from Git does not erase it from history.

8. **Use `--force-with-lease` not `--force`.** It checks that nobody else pushed to the branch after your last fetch before overwriting. `--force` does not check and will silently overwrite teammates' work.

9. **Rebase your own branches, revert on shared branches.** Rebase is for cleaning up your own history before it is public. Once a commit is on a shared branch, use `git revert` to undo it — revert adds a new commit rather than rewriting history.

10. **Delete merged branches promptly.** A long list of old branches is hard to navigate. Delete locally with `git branch -d` and remotely with `git push origin --delete` as soon as a branch is merged.

11. **Keep your branch close to main.** Do not let a feature branch drift for two weeks without rebasing. The further it drifts, the bigger the conflicts. Rebase onto main regularly while the branch is small.