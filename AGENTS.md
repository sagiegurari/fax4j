# AGENTS.md

## Project
fax4j — Java fax library. Language: Java.

## Commands
- Build: `mvn -DskipTests package`
- Test: `mvn test`
- Lint/format: `mvn verify (zero warnings)` (zero warnings)

## Rules
- No workarounds, fix root cause. Add regression tests.
- All CI green before merge; skipped job = not green. CI cancels only PR runs, ignores tags; publish never cancels.
- Changelog entry for every change; thanks only PR contributors, never issue authors.
- Badges: dynamic only, single line. No static badges.
- Generated files: edit template/source, not generated output.
- Dependencies: latest compatible; audit runtime and dev separately.
- Verify issue is real before fixing; comment fixed-in version and close fixed issues. Report before closing any PR.

## Release
Changelog in src/changes/changes.xml. Publish to Maven Central via Central Publishing + GPG (release environment secrets); GitHub release vX.Y.Z with full zip asset; Pages/Javadocs auto-deploy.

## Repo specifics
Java 17 baseline, CI Temurin 17/21. Issues #55/#12 need live fax-queue verification before closing.
