# JavaBook agent instructions

These instructions apply to Codex, Claude Code, and any other coding agent working in this repository.

## Before making changes

1. Read the [task list](docs/tasks.md) and consult the [requirements](docs/requirements.md) and [decisions](docs/decisions.md) relevant to the task.
2. Present a short plan in Brazilian Portuguese. Explain the goal, the files involved, what the students will learn, and how they can verify the result. See the [implementation plans](agents/plans.md).
3. Wait for a student to approve the proposed step. If the plan changes, explain the change and wait for approval again. Approval of a guided step allows the agent to show the code and instructions in chat.

## Guided development

- By default, show the code in chat, give the exact file path and where the code belongs, and explain what it does. The student applies it in VS Code and runs the check.
- **Never write or modify project code unless a student explicitly authorizes the agent to edit the specific files or step.** Approval of a plan, a design choice, or a request to move faster does not authorize direct code edits. Other repository edits still require approval before editing.
- Check the result together. Wait for the student's review before moving to the next step. Report checks you ran and results reported by the student accurately.

## Implementation and learning

- Choose the simplest design and code that meet the assignment and that both students can explain. Explain the concrete need for any proposed library, layer, or abstraction before adding it.
- Preserve the academic requirements. JavaBook uses a database with JPA and Hibernate. A graphical interface is optional, and Postman is sufficient for the demonstration.
- Model the relevant data relationships and Java classes before implementing a new part of the domain. When an approved change affects either model, update the corresponding diagram in the same step.
- Use clear Brazilian Portuguese names without accents for domain classes, methods, and variables, such as `Livro`, `Exemplar`, and `buscarPorTitulo`. Use the same domain terms in the requirements and diagrams. Keep standard Java and library names as provided.
- Write the root README and agent guides in plain English. Use Brazilian Portuguese for academic documentation, plans, explanations, and review notes. If a task introduces a concept the students need to explain, propose a short learning guide as part of the plan. See the [learning guide index](docs/guides/README.md).
- Use English filenames in `docs/`. Files in `docs/guides/` may use Portuguese filenames.

## Review and commits

- Finish each approved step with a report in Brazilian Portuguese. Explain what changed, how it works, what you verified, and anything that still needs review. Wait for review before moving to the next step. Mark a task complete only after human review.
- **Never create or amend a Git commit in this repository.** Only the students make commits, after reviewing the changes.
- Whenever a completed change needs a commit, include a suggested commit message **in English** in the final report.

See the [collaboration guide](agents/README.md) for a complete example of the workflow.
