# JavaBook agent instructions

These instructions apply to Codex, Claude Code, and any other coding agent working in this repository.

## Before making changes

1. Read the [task list](docs/tasks.md) and consult the [requirements](docs/requirements.md) and [decisions](docs/decisions.md) relevant to the task.
2. Present a short plan in Brazilian Portuguese. Explain the goal, the files involved, what the students will learn, and how they can verify the result. See the [implementation plans](agents/plans.md).
3. Wait for a student to approve the proposed step. If the plan changes, explain the change and wait for approval again. Approval authorizes the agent to create directories and create or edit the files covered by the plan.

## Implementation and review workflow

- Apply the approved changes directly in the repository. In chat, link the changed files and explain the key code and how the request or operation flows through it.
- Pause for student review after implementation. Run the planned tests as a separate step after a student confirms the review. Report the checks you ran and their results.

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
- After student review and verification, include a suggested commit message **in English** for changes ready to commit.

See the [collaboration guide](agents/README.md) for a complete example of the workflow.
