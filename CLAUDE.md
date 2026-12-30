# CLAUDE.md

## Git workflow

- Never commit to `main`.
- Create a new branch or switch branches only when the user says so.
- Put all new code on the branch the user last chose, including in later work sessions.
- If the current branch is `main` and the user has not named a branch, ask which one to use before committing.
- Before each commit, run `git branch --show-current` and confirm it is the chosen branch.
