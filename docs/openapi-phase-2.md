# OpenAPI Phase 2 Status

## Current state (2026-12-03)

Phase 2 is active. The Phase 1 endpoint and role inventory is accepted; its
baseline and verification are recorded in
[`api-contract-phase-1-inventory.md`](api-contract-phase-1-inventory.md).

Springdoc `2.10.1` is now included through
`springdoc-openapi-starter-webmvc-ui`. `OpenApiConfig` supplies the HORT API
title, the `v1` contract version, and a global HTTP bearer/JWT security scheme.
Swagger UI and the OpenAPI document are publicly readable through the
`permitAll` matchers in `SecurityConfig`, as verified manually and by integration
tests. The `/api/v1` operations themselves remain bearer-authenticated and keep
their operation-level role checks.

The OpenAPI JSON is generated dynamically at `/v3/api-docs` and is saved in
the repository as [`openapi.json`](../openapi.json). It contains 14 paths and
all 22 operations. The document has a global bearer/JWT security requirement
and shared Problem Details responses.
All 22 operations have
explicit, unique operation IDs, tags, summaries, role descriptions, and success
responses with schemas and the actual `200`, `201`, or `204` status. Springdoc
derives JSON request-body schemas and validation constraints from controller
signatures and Bean Validation DTO annotations. A shared `ProblemDetail`
schema and `application/problem+json` error responses are added for applicable
input, authorization, not-found, conflict, and server errors. A GitHub Actions
workflow now regenerates the JSON from the Spring integration-test context and
rejects drift. The first hosted run exposed a Docker API mismatch; the workflow
now pins the test client to API 1.40. The next run passed all 46 tests and
identified three existing Spotless violations, which were formatted. The
latest hosted run passed Maven verification, Spotless, and OpenAPI drift
checking. OpenAPI-aware breaking-change checks remain unfinished.

The coordinated branch is `feat/openapi-phase-2`, created from `main`. The
workspace branch has the same name.

The shared Eclipse formatter profile now exists at
[`formatter/Hort-Formatter.xml`](../formatter/Hort-Formatter.xml). The backend
was formatted with that profile; `./mvnw spotless:check` and `./mvnw verify`
both pass. Formatting normalized 48 existing Java files and the `pom.xml` so
the configured repository-wide check is clean.

## Verification at phase start

- `./mvnw verify`: passed, 42 tests, 0 failures and 0 errors. Integration tests
  exercise API role checks and PostgreSQL tenant isolation/RLS.
- Frontend `pnpm typecheck`: passed for the web app.
- Frontend `pnpm build`: passed for the web app.
- Frontend `pnpm lint`: incomplete because `expo` is not installed for the
  mobile template. No dependency installation was performed.
- Keycloak realm JSON parses successfully.
- Real-token Keycloak smoke test was not run because it uses local credentials.

## Implementation sequence

1. [x] Add and configure Springdoc in the backend without weakening API
   security.
2. [x] Document API metadata, bearer authentication, stable operation IDs,
   request and response schemas, validation, and Problem Details errors for
   every active `/api/v1` operation.
3. [x] Generate and save a deterministic `openapi.json`; verify its security
   behavior and completeness against the accepted inventory.
4. [x] Add a repeatable regeneration/drift check to backend CI.
5. Add an OpenAPI-aware breaking-change check against the agreed baseline.
6. Run backend verification and report any cross-boundary implications before
   declaring Phase 2 complete.

## Open decisions and constraints

- Keep the OpenAPI contract backend-owned and generated from the running
  Spring application.
- Do not add handwritten TypeScript transport DTOs or begin the generated
  TypeScript client; that belongs to Phase 3.
- Do not change API behavior or compatibility policy as an incidental effect
  of documentation. Record any newly discovered contract mismatch here and in
  the workspace roadmap, and resolve it explicitly before publishing the
  affected contract.
- Select and document the compatibility tool and comparison baseline as part
  of the implementation, then keep that decision reproducible in build config.

## Change log and next step

| Date | State and verification | Next step |
| --- | --- | --- |
| 2026-12-02 | Phase 1 accepted; 42 backend tests passed. OpenAPI tooling and artifact absent. | Add Springdoc and define secure contract generation. |
| 2026-12-02 | Initial Springdoc setup (superseded): metadata and bearer/JWT scheme configured; 44 tests passed while documentation endpoints still required authentication. The formatter profile had not yet been added. | Add stable operation IDs and describe schemas and Problem Details responses across `/api/v1`. |
| 2026-12-02 | Added stable IDs and success response schemas for all 22 operations, shared Problem Details responses, and public docs access while API operations retain JWT security. `./mvnw verify`: 45 tests passed. | Generate and commit deterministic `openapi.json`; compare all paths, schemas, statuses, and errors with the accepted inventory. |
| 2026-12-02 | Added `formatter/Hort-Formatter.xml`, formatted the backend, and updated the local developer guide. `./mvnw spotless:check` and `./mvnw verify` pass. | Continue with deterministic OpenAPI artifact generation. |
| 2026-12-03 | Saved sorted `openapi.json` from the generated Spring document. Focused OpenAPI integration tests passed (3/3), and `./mvnw verify` passed (45/45); the artifact contains 14 paths, 22 unique operation IDs, global bearer security and Problem Details error schemas for all operations. | Automate artifact regeneration and fail verification when the saved contract drifts. |
| 2026-12-03 | Added `.github/workflows/backend-ci.yml`, an integration-test exporter writing only under `target/`, and `scripts/check-openapi-drift.py`. Local `./mvnw --batch-mode verify` passed (46/46), `./mvnw --batch-mode spotless:check` passed, and the drift script reports the contract is up to date. GitHub-hosted execution awaits a push or pull request. | Select an OpenAPI-aware compatibility checker and define its comparison baseline. |
| 2026-12-03 | The first GitHub Actions run failed because the runner requires Docker API 1.40 while docker-java tried API 1.32. Set `-Dapi.version=1.40` for CI Maven tests, matching docker-java's supported API-version configuration. | Push this fix and confirm the hosted workflow passes. |
| 2026-12-03 | Re-ran the full suite with `./mvnw --batch-mode -Dapi.version=1.40 verify`: 46/46 tests passed. Spotless, YAML parsing, and OpenAPI drift checks passed too. The fix is ready to push; GitHub's rerun is still pending. | Confirm the hosted CI run passes, then begin the OpenAPI breaking-change check. |
| 2026-12-03 | The hosted rerun passed all 46 tests but Spotless found three formatting violations in existing integration tests. Formatted only those fields; `./mvnw --batch-mode -Dapi.version=1.40 clean verify` passed (46/46), a fresh uncached `spotless:check` passed for all 100 Java files, and the OpenAPI drift check passed. | Push the formatter cleanup and confirm the next hosted run is green. |
| 2026-12-03 | Hosted run [47071097035](https://github.com/byk3v/hort-backend/actions/runs/47071097035) passed Maven verification (46 tests), Spotless, and OpenAPI drift checking. | Select an OpenAPI-aware compatibility checker and define its comparison baseline. |

To regenerate and check locally, run from the backend repository root. The
integration test starts the same Testcontainers PostgreSQL fixture used by the
other backend integration tests and writes the generated document under
`target/`:

```bash
./mvnw --batch-mode verify
python3 scripts/check-openapi-drift.py
./mvnw --batch-mode spotless:check
```

The workflow runs on pushes to `main`, pull requests targeting `main`, and
manual dispatch. It needs no credentials or deployment secrets. It only runs
on GitHub-hosted runners and does not SSH to, deploy to, or change the Hetzner
server. `git pull` on Hetzner only receives the source changes. The exporter is
test code and writes under ignored `target/`; it does not change the runtime
JAR. Running the Maven verification suite on Hetzner would require Docker for
the repository's existing Testcontainers tests; a plain `git pull` does not
run them.

Update this status, the change log, and the workspace roadmap in the same
implementation change after each increment. Always leave the exact next action
clear for the next work session.
