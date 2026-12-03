#!/usr/bin/env bash
set -euo pipefail
# This script is for the disposable Actions checkout only, never a developer working tree.
[[ "${GITHUB_ACTIONS:-}" == true ]] || { echo 'Actions runner only'; exit 1; }
branch=main
for attempt in 1 2 3; do
  git fetch --no-tags origin "$branch"
  git reset --hard FETCH_HEAD
  # Remove only generated untracked files from the previous attempt in the isolated checkout.
  git clean -fd -- problem_solve assets
  python -m unittest discover -s .github/tests -v
  # Exit 3: registration failed, but the rest was refreshed. Publish it, then fail the run.
  status=0
  python .github/scripts/maintain.py --mode "$MODE" --target-date "$TARGET_DATE" --problem-title "$PROBLEM_TITLE" --problem-url "$PROBLEM_URL" || status=$?
  [[ $status == 0 || $status == 3 ]] || exit "$status"
  git add -- problem_solve assets/algorithm-grass.svg assets/problem-duty.svg README.md
  git diff --cached --stat
  if [[ "$DRY_RUN" == true ]]; then
    git diff --cached --name-status
    exit "$status"
  fi
  if git diff --cached --quiet; then echo 'No changes'; exit "$status"; fi
  git config user.name 'github-actions[bot]'
  git config user.email '41898282+github-actions[bot]@users.noreply.github.com'
  git commit -m 'chore: reconcile algorithm study [skip ci]'
  base=$(git rev-parse HEAD^)
  if git push origin HEAD:main; then exit "$status"; fi
  # Retry only when remote advanced; other errors (permission, auth) remain explicit failures.
  git fetch --no-tags origin "$branch"
  if [[ $(git rev-parse FETCH_HEAD) == "$base" ]]; then
    echo '::error::Push failed without a remote branch change'; exit 1
  fi
  echo "Remote advanced during attempt $attempt; regenerate from latest main"
  sleep "$((attempt * 2))"
done
echo '::error::Push race persisted after 3 attempts. Run maintenance again.'
exit 1
