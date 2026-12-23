# How changes are made

Every change follows the same path. No commit goes straight to `main`.

1. **Issue.** Describe the problem and when it counts as done.
2. **Design.** For a choice that is hard to undo, write the options and the reason in [docs/decisions](docs/decisions/). A small fix does not need this step.
3. **Branch.** Start from `main`. Use a name such as `fix/slow-ai-test` or `feature/decision-rule`.
4. **Test first.** Write a test, see it fail for the right reason, then write the code.
5. **Check.** Run `powershell -ExecutionPolicy Bypass -File scripts\check.ps1` with Docker running. Add `-Image` when the build, the configuration or the Docker files change. Try changes to the screen in a browser.
6. **Review your own diff.** Look for leftovers, secrets and personal data.
7. **Pull request.** Fill in the template and link the issue. Keep one topic in each pull request.
8. **Merge.** The owner merges after reading it.
9. **Release.** Tag a version when users would notice the change, and say what changed.

## Rules

- Code, comments, commit messages and documents are in English.
- Never commit `.env`, real tickets, customer data or Excel files from a real system.
- AI must not write repair steps. See [decision 1](docs/decisions/0001-ai-never-writes-steps.md).
- A change to the search needs accuracy numbers from before and after. Wrong answers must stay at zero. See [evaluation](docs/evaluation.md).
- Do not change a database migration after it was released. Add a new one.

GitHub Actions is switched off, so the checks run on your own computer. Write the result in the pull request.
