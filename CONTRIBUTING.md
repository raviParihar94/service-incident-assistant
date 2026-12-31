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

## Coding standard

| Code | Standard | Checked by |
|---|---|---|
| Java layout | Google Java Style, with 4 spaces and 120 characters instead of 2 and 100 | Spotless with Palantir Java Format |
| Java names, size, common mistakes | Google Java Style names, and the limits in [checkstyle.xml](backend/config/checkstyle.xml): 40 lines and 10 decisions in a method | Checkstyle |
| JavaScript | The recommended rules of ESLint, and the limits in [eslint.config.js](frontend/eslint.config.js) | ESLint |

Two habits differ from Google Java Style on purpose: a short `if` may have no braces, and not every public class has a comment.

`.\backend\mvnw.cmd -f backend/pom.xml spotless:apply` formats the Java code. `check.ps1` fails if a rule is broken. Do not switch a rule off for one place. Change the code, or change the rule for everybody and say why.

After the tests, `backend/target/site/jacoco/index.html` shows which lines they ran.

## Rules

- Code, comments, commit messages and documents are in English.
- Never commit `.env`, real tickets, customer data or Excel files from a real system.
- The bot must not raise a ticket, and must not sound as if it did. It asks the user to raise one.
- AI must not write repair steps. See [decision 1](docs/decisions/0001-ai-never-writes-steps.md).
- Words, answers and limits that decide what the bot does belong in [rules.yml](backend/src/main/resources/rules.yml), not in Java.
- A change to the search needs accuracy numbers from before and after. Wrong answers must stay at zero. See [evaluation](docs/evaluation.md).
- Do not change a database migration after it was released. Add a new one.

GitHub Actions is switched off, so the checks run on your own computer. Write the result in the pull request.
