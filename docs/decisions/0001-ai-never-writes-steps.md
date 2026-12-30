# 1. AI never writes repair steps

**Status:** Accepted

## Situation

Users follow the steps on systems that hold invoices, tax numbers and stock. A step that sounds right but is wrong costs more than no answer.

## Options

1. **A language model writes the answer** from similar tickets (standard RAG). Natural text, covers every question, but it can invent a step.
2. **A language model rewrites approved steps** in simpler words.
3. **Show approved steps as they are.** AI only helps to find the right one.

## What we saw

Option 2 was built and tried with `llama3.2` and `llama3`. Both changed the meaning of some demo steps. A check for new numbers, codes and links was added, but it cannot notice a changed meaning.

## Decision

Option 3. A step reaches a user only if a person with the approver role published it. The rewriting code stays in the project, switched off (`simple-words: false`), so a better model can be tried later.

## Cost

- Someone has to write each fix. Without one, the user gets similar incidents and the advice to raise a ticket, not steps.
- The text is less conversational.
- Coverage grows only as fast as the team approves fixes, so the screen shows the team its most frequent problems first.
