#!/usr/bin/env bash
# Runs every automated check. Needs: JDK 17+, Maven 3.9+, Node 20+.
set -e
echo "== Backend: compile + unit tests =="; (cd backend && mvn -q test)
echo "== Frontend: install, test, build =="; (cd frontend && npm install --no-audit --no-fund && npm test && npm run build)
echo "All checks passed."
