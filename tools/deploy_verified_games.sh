#!/usr/bin/env bash
# Deploy the exact tested checkout; never apply historical CI patches.
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
repo=avaiyakrushal/KING-Plus
branch=work/king-bolohi-parity-start
project=king-plus-2f365
[[ "$(git branch --show-current)" == "$branch" ]] || { echo 'Wrong development branch'; exit 1; }
[[ -z "$(git status --porcelain)" ]] || { echo 'Commit all changes and verify first'; exit 1; }
sha=$(git rev-parse HEAD)
remote=$(gh api "repos/$repo/git/ref/heads/$branch" --jq '.object.sha')
[[ "$sha" == "$remote" ]] || { echo 'Local HEAD does not match remote branch'; exit 1; }
run=$(gh api "repos/$repo/actions/workflows/kingplus-android-verification.yml/runs?head_sha=$sha&status=success&per_page=100" --jq '.workflow_runs | map(select(.conclusion == "success")) | first | .html_url // empty')
[[ -n "$run" ]] || { echo 'No successful full verification for exact SHA; deployment blocked'; exit 1; }
echo "Verified workflow: $run"
[[ "${KINGPLUS_DEPLOY_SHA:-}" == "$sha" ]] || { echo 'Set KINGPLUS_DEPLOY_SHA to the verified exact commit SHA to approve deployment'; exit 1; }
# Uses existing authenticated Firebase identity / ADC; no credentials written here.
python3 tools/production_smoke_check.py
npm ci --prefix functions
npm ci --prefix tests/firestore
./tests/firestore/node_modules/.bin/firebase deploy --project "$project" --only functions,firestore:rules,firestore:indexes --non-interactive
