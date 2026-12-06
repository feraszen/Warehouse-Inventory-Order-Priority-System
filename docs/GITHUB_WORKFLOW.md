# GitHub workflow and test evidence

[![CI Pipeline](https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System/actions/workflows/maven.yml/badge.svg)](https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System/actions/workflows/maven.yml)

## Continuous integration

The workflow in `.github/workflows/maven.yml` runs on every push, every pull request, and manual dispatch. It uses Java 17 and Maven:

```bash
mvn --batch-mode --no-transfer-progress clean verify
```

Maven compiles the application, runs the existing JUnit tests, and packages the Spring Boot JAR. A failed test fails the job. This workflow does not deploy the application.

Open [Actions](https://github.com/feraszen/Warehouse-Inventory-Order-Priority-System/actions), select a run, and check:

- **Build, test and package**: Maven logs and build outcome.
- **Summary**: actual test counts by suite, including failures, errors and skipped tests.
- **Artifacts / junit-reports**: XML and text reports, retained for 30 days, including when tests fail.
- **Artifacts / warehouse-application**: built JAR after a successful build, retained for 14 days.

The existing suite covers controllers, services, BST, sorting and validation. It does not establish browser behavior or connectivity to your local MySQL database. Test totals are calculated from each run rather than assumed from an earlier result.

## Raise changes regularly from VS Code on Windows

In the project terminal (UCRT64), first synchronize before editing:

```bash
git pull --ff-only origin main
```

After a meaningful change:

```bash
git status
git diff
mvn clean verify
```

Stage the files you intend to upload with the **+** button in VS Code Source Control. Review the staged changes, then:

```bash
git diff --cached
git commit -m "fix: describe the change"
git push origin main
```

Examples of focused commit messages:

- `fix: correct product controller validation and responses`
- `test: cover invalid product requests`
- `docs: explain dashboard setup and test execution`

GitHub Actions starts after the push. Local saves alone are not uploaded. Check the green result in Actions before continuing. Reports are saved in Actions artifacts rather than committed under `target/`.

If push is rejected because the remote contains new commits, commit your local changes, run `git pull --rebase origin main`, resolve any reported conflicts, and push again. Do not force-push to main.

## Optional feature branches

```bash
git switch -c feature/describe-change
# Edit, test, stage, and commit the intended files.
git push -u origin feature/describe-change
```

Open a pull request into main and review its CI result before merging. To require this result before merging, enable a branch rule for main requiring the **build-and-test** check after its first successful run.

Do not commit database passwords or tokens. Supply local credentials through environment variables or ignored local configuration.
