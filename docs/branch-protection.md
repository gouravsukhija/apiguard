# Protecting main

The repository policy requires pull requests. A committed ruleset file does not enable GitHub enforcement. Check **Settings ? Rules ? Rulesets** for an active rule targeting `main`. Private repositories on GitHub Free cannot enable this rule. Keep write access restricted to maintainers while enforcement is unavailable.

## Server enforcement

When supported, review [the proposed ruleset](../.github/main-ruleset.json) and import it under **Settings ? Rules ? Rulesets ? New ruleset ? Import a ruleset**. Check for overlapping rules before activating it.

- Target only `refs/heads/main`. No bypass actors. Block deletion and force pushes.
- Require a pull request, resolved conversations, linear history and squash merges.
- Require the latest base branch and successful GitHub Actions jobs `source` and `container`. The manual `analyze` example deliberately fails on incompatible inputs and is excluded.
- With a single maintainer, require zero independent approvals so the maintainer can merge their own passing PR. The maintainer reviews outside contributions. Once a second trusted reviewer has write access, add them to CODEOWNERS and require one independent code-owner approval.

Verify enforcement in the branch rules view and on a test PR with checks pending. Do not test by force-pushing or deleting the default branch.

## Optional local safeguard

Review [scripts/pre-push](../scripts/pre-push) first. In a normal checkout, run these commands in Git Bash or a POSIX shell from the repository root.

~~~sh
hook=$(git rev-parse --git-path hooks/pre-push)
if git config --get core.hooksPath >/dev/null || test -e "$hook" || test -L "$hook"; then
  echo "Existing hook setup detected. Integrate the guard manually."
else
  mkdir -p "$(dirname "$hook")"
  install -m 755 scripts/pre-push "$hook"
fi
~~~

This copy affects only the current checkout. It blocks pushes targeting `main` on any remote, including branch deletion and multi-ref pushes. Local hooks can be bypassed. They do not restrict browser edits, API writes, other clones or administrators. Review and reinstall the hook after changes.
