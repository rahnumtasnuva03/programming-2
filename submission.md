# Submission guide

The archive includes the project source. The separately supplied Git bundle retains local commits, merged feature branches and a release candidate tag. These are actual local development steps in the preparation workspace, not a student's hosted PR history. The assignment requests instructor access before development begins; this cannot be retroactively satisfied by uploading the completed project. Be transparent about the timing and assistance and ask the instructor how to proceed.

## Run and review

1. Install JDK 17+ and Maven 3.9+. Open the project directory in IntelliJ IDEA or a terminal.
2. Run `mvn clean verify`, then `java -jar target/campus-library-1.0.0.jar`. Follow the README's sample usage. Check restart and loan restoration.
3. Review each class and the UML. Add your actual contributor name to README and confirm the selected MIT license with the instructor.

## Preserve the local Git history

If Git is installed, save the separately supplied `campus-library.bundle` in your working directory and run:

```sh
git clone campus-library.bundle campus-library
cd campus-library
git fetch origin 'refs/heads/feature/*:refs/heads/feature/*'
git log --graph --oneline --all
```

Use the cloned folder (not a separate ZIP extraction) for subsequent changes. Set your own Git author identity before making commits. Create a new, empty GitHub or GitLab repository and share it with your instructor. In the clone, set the remote URL to the actual URL of that new repository using `git remote set-url origin` followed by the URL. Run `git push -u origin main`, then `git push origin --all` to publish the branches. Create real hosted issues using the backlog in `docs/user-stories.md` and link relevant commits. Make actual review changes in a feature branch and open a real pull/merge request; do not fabricate earlier hosted history.

## Final release

After successful build/test, name and documentation updates, and instructor approval of the submission process, merge remaining work into main. Update the release notes to record verified results. On the final main commit, run:

```sh
git tag -a v1.0.0 -m "Campus Library 1.0.0"
git push origin main
git push origin v1.0.0
```

Create the corresponding GitHub/GitLab release from `v1.0.0` and include the release notes. Submit the actual repository URL and ensure the instructor has access. Do not submit the ZIP or candidate tag in place of the hosted repository URL unless instructed otherwise.
