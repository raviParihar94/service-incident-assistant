# 4. Use a fixed workflow, not an agent

**Status:** Accepted

## Situation

An agent lets a language model decide the next action and call tools in a loop. It is a popular design for assistants.

## Options

1. **Agent.** Flexible, handles unplanned requests. Harder to test, slower, and it can take a wrong action.
2. **Fixed workflow.** Code decides the next step from the state of the conversation.

## Decision

Fixed workflow. The path is known in advance: find the problem, ask for the screen, guide the steps, ask the user to raise a ticket if it fails. Each state can be tested, and the same input gives the same result.

## When this should change

An agent becomes useful when the assistant must look things up in other systems, for example the status of an invoice. The first version should then:

- have read-only tools
- stop after a small number of steps
- record every call
- ask the user before anything is changed
