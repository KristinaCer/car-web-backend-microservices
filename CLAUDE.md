# CLAUDE.md

## Git workflow

- Never commit to `main`.
- Create a new branch at the start of every work session, before the first commit, from an up-to-date `main`. Do not reuse a branch from an earlier session.
- Keep all of a session's commits on that session's branch.
- Before each commit, run `git branch --show-current` and confirm it is not `main`.
