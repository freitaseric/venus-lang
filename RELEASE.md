# Releasing Venus

This is the release flow for people and agents. Agents: publish a release only when the owner asks for it, because
pushing the tag makes it public.

The examples use `0.3.0`. Replace it with your version.

## How it works

- The version lives only in `build.gradle.kts`. During development it ends in `-SNAPSHOT`.
- Pushing a `v*` tag starts `.github/workflows/release.yml`. It tests and builds an executable for each platform and
  one jar for all of them, checks that `venus --version` matches the tag, and publishes the release on GitHub.
- The release notes are the commit titles since the previous tag, except `chore: release ...`. Check the titles before
  you push: they become public as written.
- The install commands in `README.md` always download the latest release.

## Before you start

- You are on `main`, up to date with `origin/main`, with no uncommitted changes.
- The status and grammar in `README.md` match the code.
- If you changed the build or the workflow, run it without publishing: `gh workflow run release.yml --ref main`.

See what goes into the release:

```bash
git log --reverse --format='- %s' "$(git describe --tags --abbrev=0 --match 'v*')..HEAD"
```

## Publish

1. In `build.gradle.kts`, remove `-SNAPSHOT` from the version: `version = "0.3.0"`.

2. Run the tests:

   ```bash
   ./gradlew test
   ```

3. Commit only that change:

   ```bash
   git commit -m "chore: release v0.3.0" build.gradle.kts
   ```

4. Create an annotated tag. The message is the version and its theme:

   ```bash
   git tag -a v0.3.0 -m "Venus v0.3.0: control flow"
   ```

5. Push the branch and the tag together:

   ```bash
   git push --atomic origin main v0.3.0
   ```

6. Follow the workflow until it ends:

   ```bash
   gh run list --workflow release.yml --limit 1
   gh run watch <run-id> --exit-status
   ```

7. Check that the release has the notes, `venus.jar` and five `.tar.gz` files (macOS and Linux for arm64 and x64, and
   Windows x64):

   ```bash
   gh release view v0.3.0
   ```

## After the release

Before the next feature, set the next version with `-SNAPSHOT` in `build.gradle.kts` (for example, `0.4.0-SNAPSHOT`) and
commit it as `chore: start 0.4.0 development`. The owner chooses the number.

## If the workflow fails

Nothing is published unless every platform builds. Read the log with `gh run view <run-id> --log-failed`.

- **Temporary failure**, such as a network error: run `gh run rerun <run-id> --failed`.
- **The code, build or version is wrong:** fix it in a new commit and release the next patch version, such as `0.3.1`.

Do not move or delete a tag that was already pushed. If you think it is necessary, ask the owner first.
