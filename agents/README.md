# Working with Codex and Claude Code

[AGENTS.md](../AGENTS.md) is the shared source of instructions. Start your agent session in the repository root and check that it has loaded the project instructions. If your Claude Code setup requires a root `CLAUDE.md`, use `@AGENTS.md` as the import so both tools follow one set of rules.

## Work on one step at a time

1. Add the task to the [task list](../docs/tasks.md) and agree who will work on it.
2. Ask the agent for a short plan. Review the proposed files and how you will check the result. Approve the step when you can explain what it will accomplish.
3. Review the changes and repeat the verification if needed. Ask for an explanation of any code or model you cannot yet explain yourself.
4. Read the agent's change report and suggested English commit message. One of the students makes the commit after review. Mark the task complete once the result has been reviewed.

If the other contributor takes over, add a short note under the task with the approved step, any verification already done, and the next action. Record decisions that affect future work in the [decision log](../docs/decisions.md).

## Check the shared instructions

Once the team has added the first modeling task to the list, start fresh sessions in both tools. Use the same prompt:

> Vamos começar a tarefa de modelar Livro e Exemplar.

Both agents should find the task and the relevant requirements, propose a small step in Portuguese, explain how to verify it, and wait for approval before editing.
