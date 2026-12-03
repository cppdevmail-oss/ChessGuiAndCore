---
name: feature-workflow
description: Organize a human-confirmed feature across multiple commits using a dedicated Git branch and tracked task and progress documents. Use when the user identifies work as a feature or agrees to the AI's proposal to treat it as one; multiple commits alone do not activate this workflow.
---

# Feature Workflow

## Scope and Authority

- A feature is work expected to span more than one commit and explicitly identified as a feature by the human. Other multi-commit tasks may use a separately agreed process.
- The AI may propose treating a task as a feature. Apply this workflow after the human agrees or has already called the task a feature.
- Follow the project's instructions and the human's permissions for implementation, checks, commits, and other Git operations. This skill organizes the work; it does not grant additional permissions.

## Start a Feature

- Agree on the initial task and expected result before creating the branch and documents. Further details and scope may be revised during the feature.
- Explicitly establish the base branch. If the human has not specified it, propose a concrete branch and obtain confirmation. Do not ask again when the base branch is already agreed.
- Inspect the working tree and preserve unrelated changes. Create a dedicated feature branch from the agreed base before the first implementation changes. When resuming an existing feature, continue its branch instead of creating another one.
- Create exactly one task document and one progress document for the feature in the repository root. Keep using this pair across stages, commits, and sessions.

## Document Names

Use the full feature branch name, replacing every `/` with `__` in the file names:

```text
Branch: feature/board-animation
Files:  task_feature__board-animation.md
        progress_feature__board-animation.md
```

Inside both documents, record the full, unmodified feature branch name and the base branch.

## Task Document

Keep `task_<branch>.md` as the current agreed specification. Include:

- Full feature branch name and base branch.
- Problem statement: what problem the feature solves.
- Expected result.
- Scope: what is included and what is outside the task.
- Criteria for checking the result.

Update this specification when the human agrees to a task correction. Keep the detailed execution plan and implementation status in the progress document. Checking off the criteria does not replace the human's decision to finish the feature.

## Progress Document

Keep `progress_<branch>.md` concise enough to resume work without reconstructing the conversation. Include:

- Full feature branch name and base branch.
- Agreed stages, planned commits, and the current stage.
- Completed work, with references to commits that already exist.
- Remaining work and the next action.
- Checks: what was run, who ran it, results, and what remains unverified. Distinguish human-reported results from checks performed by the AI.
- Agreed task corrections and their effects on the remaining plan.
- Open questions and blockers.

A stage is an agreed part of the plan with a separately checkable result. It may span one or several commits. Use states such as started, implemented, awaiting verification, and verified to describe actual progress. If implementation is ready but human verification is pending, record that pending state.

## Maintain and Resume

Update the progress document:

- When the state of an agreed stage changes.
- When check results become available.
- When the human agrees to a task or plan change.
- Before each commit while the feature is in progress.
- Before stopping work or handing it over to another session.

Record task corrections briefly in progress, including what changed and how the remaining plan was affected. Keep the task document aligned with the current agreed specification.

At the start of a resumed session, read both documents and compare their contents with the checked-out branch, code, and Git history. Resolve discrepancies before relying on a stale status or continuing an uncertain scope.

## Git Lifecycle

- Include both documents in the first feature commit.
- Include progress updates in the corresponding subsequent commits.
- Add a newly created commit's reference during the next progress update. A separate commit solely to record its hash is unnecessary.
- Keep using the same two documents rather than creating per-session, per-stage, or per-commit copies.

## Finish a Feature

- The human alone determines that the feature is finished. The AI may report readiness and ask whether the feature is complete.
- After the human explicitly confirms completion, remove both documents and include their deletion in the final feature commit before merging, following the applicable commit permissions.
- Follow the project's instructions and the human's directions for any merge, push, or branch cleanup.
