# Security policy

## Reporting a problem

If you find a security issue in this repository, such as a committed secret or a vulnerable
dependency, please use GitHub's **Report a vulnerability** button on the Security tab rather
than opening a public issue.

## What this project does

- It holds no credentials. The only website it uses is the public demoqa.com practice form,
  which needs no account.
- Test data is fictional and uses the reserved `example.com` mail domain; a test checks this.
- Test runs write only under `target/`, never into committed files.
- Dependabot and the dependency-review workflow watch for vulnerable dependencies, which
  matters for Apache POI because it parses files.

## Supported versions

Only the latest commit on `master` is maintained.
