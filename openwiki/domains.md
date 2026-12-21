---
type: "Reference"
title: "Domains"
description: "The five trace-link recovery and inconsistency-detection domains of ArDoCo REST: endpoint paths, required multipart inputs, TraceLinkType prefixes, runner classes, the shared run-or-reuse execution machinery, and the payload shape each family returns."
tags: [domains, trace-link-recovery, runners, api-endpoints, inconsistency-detection, naming]
openwiki_generated: true
verified:
  - by: openwiki/0.11.0
    at: 2026-12-21T14:27:59.704Z
sources:
  - id: openwiki-source-2355f81d7cf522f8dbdaabd4
    resource: repo://pom.xml
  - id: openwiki-source-176362edb7d4360cef66ced2
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/ArDoCoApiResult.java
  - id: openwiki-source-17e67da21bbb452f6e1b70e3
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/TraceLinkType.java
  - id: openwiki-source-a420f4179889786e59957253
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractController.java
  - id: openwiki-source-3fd9f130687bd87d75f9c8c3
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArCoTLController.java
  - id: openwiki-source-973f8fea30d6b321ca0bc401
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCodeController.java
  - id: openwiki-source-c909e387f9efb6c793afd176
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/InconsistencyController.java
  - id: openwiki-source-868d81e0a1f2a13b4e9c338d
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ResultController.java
  - id: openwiki-source-cad26ad9528b11695a3827dd
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/SwattrController.java
  - id: openwiki-source-0acda492e39a2ad0bb187742
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/TransArCController.java
  - id: openwiki-source-f87cef149b8ee233b9ee8a19
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/InconsistencyConverter.java
  - id: openwiki-source-98e8b8003b4c402c08f37fcd
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/ModelFormatTypeConverter.java
  - id: openwiki-source-1c5a7ae3754c990399f4ebd1
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/TraceLinkConverter.java
  - id: openwiki-source-fbe8e79a4110d3bef05db863
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractRunnerTLRService.java
  - id: openwiki-source-7bd24768d2608b53467fb2b9
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ArCoTLService.java
  - id: openwiki-source-3045a1cd9ce471ebe02861ef
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ArDoCodeService.java
  - id: openwiki-source-3157630af64e82df72dafabe
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/InconsistencyService.java
  - id: openwiki-source-dcb821af11b2c9f3ac31b92e
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ResultService.java
  - id: openwiki-source-da48cc21ffc5f8b3381f120c
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/SwattrService.java
  - id: openwiki-source-acbdf428d2e259e5081ff37f
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/TransArCService.java
  - id: openwiki-source-0ead47b845f38f77026ad2b9
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractTLRControllerTest.java
  - id: openwiki-source-afbc8fe03b772afdcb77babf
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCoForSadSamCodeControllerTest.java
generated: { by: "openwiki/0.11.0", at: "2026-12-21T14:27:59.704Z" }
---

# Domains

This repository exposes several closely related trace-link recovery workflows. The business domain is ArDoCo-based recovery of trace links between software artifacts, plus one workflow that additionally detects inconsistencies between documentation and an architecture model. The current code names are authoritative; see [Naming notes](#naming-notes) for the drift between product names, trace-link labels, runner classes, and endpoint names.

## Trace-link recovery families

The controller layer shows four trace-link recovery families, each with a dedicated controller, a dedicated service, and a dedicated runner class:

| Family | Controller | Base path | `TraceLinkType` | ID prefix | Runner class | Required multipart inputs |
| --- | --- | --- | --- | --- | --- | --- |
| **ArDoCode (sad-code)** — documentation plus code | `ArDoCodeController` | `/api/ardocode` | `SAD_CODE` | `ardocodeResult` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Ardocode` | `projectName`, `inputText`, `inputCode` |
| **ArCoTL (sam-code)** — architecture model plus code | `ArCoTLController` | `/api/arcotl` | `SAM_CODE` | `arcotlResult` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Arcotl` | `projectName`, `inputArchitectureModel`, `inputArchitectureModelFormat`, `inputCode` |
| **SWATTR (sad-sam)** — documentation plus architecture model | `SwattrController` | `/api/swattr` | `SAD_SAM` | `swattrResult` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Swattr` | `projectName`, `inputText`, `inputArchitectureModel`, `inputArchitectureModelFormat` |
| **TransArC (sad-sam-code)** — documentation, architecture model, and code | `TransArCController` | `/api/transarc` | `SAD_SAM_CODE` | `transarcResult` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Transarc` | `projectName`, `inputText`, `inputArchitectureModel`, `inputArchitectureModelFormat`, `inputCode` |

Every family controller exposes the same two endpoints, both consuming `multipart/form-data`:

- `POST /api/<family>/start` — starts the pipeline and immediately returns the request ID; the result is retrieved later.
- `POST /api/<family>/start-and-wait` — starts the pipeline and blocks until the result is available (or the wait budget expires).

The ID prefix comes from the `TraceLinkType` enum (`TraceLinkType.java`), which each controller binds to its family in its constructor. The prefix both identifies the family in the Redis key and lets `TraceLinkType.fromId(id)` recover the type from any ID — which is how the cross-family result endpoints and the `traceLinkType` field of every response work (see [Request IDs and result caching](concepts/request-ids-and-caching.md) and [Response and error model](concepts/response-and-error-model.md)).

## Inconsistency detection

The `InconsistencyController` (`/api/find-inconsistencies`) adds a distinct workflow: trace-link recovery (sad-sam) combined with inconsistency detection. It uses the same multipart input style as `SwattrController` (`projectName`, `inputText`, `inputArchitectureModel`, `inputArchitectureModelFormat`, optional `additionalConfigs`), but it instantiates `edu.kit.kastel.mcse.ardoco.id.execution.runner.InconsistencyDetection` instead of a TLR runner and delegates to `InconsistencyService`.

Two properties distinguish this domain from the plain recovery families:

1. **It reuses the `SAD_SAM` trace-link type and its `swattrResult` prefix.** `InconsistencyController` overrides `generateRequestId` so its IDs are `swattrResultInconsistency:<projectName><hash>` instead of `swattrResult:<projectName><hash>`. That extra segment keeps inconsistency results keyed separately from plain SWATTR results even though both families share the same `TraceLinkType`, the same input set, and even the same `SAD_SAM` payload shape for trace links.
2. **Its response payload is richer.** `InconsistencyService` converts the sad-sam trace links *and* `result.getAllInconsistencies()` (via `InconsistencyConverter`) and returns them with the two-argument `ArDoCoApiResult` constructor — a populated `inconsistencies` array. The four recovery families use the single-argument constructor, which sets `inconsistencies` to the literal `[]`. Inconsistency entries carry `type` and `reason`, plus `sentenceNumber` for `TextEntityAbsentFromModel` and `modelElementId` (the value of `Inconsistency.getModelInstanceUid()`) for `ModelEntityAbsentFromText`.

This domain matters not just because of the different response type: it reflects a different runner setup path (`InconsistencyDetection.setUp` takes the text file, the architecture-model file, and the model format directly, rather than `ArchitectureConfiguration`/`CodeConfiguration` objects) and a different request-ID prefix.

## Result retrieval and polling

The application distinguishes between:

- starting a pipeline and immediately returning a request ID
- starting a pipeline and waiting for a result (bounded by `tlr.timeout.seconds`, 60 s; a `202 Accepted` response with a timeout message means the wait expired)
- retrieving a result later by ID
- waiting for a result later by ID

`ResultController` exposes the shared retrieval endpoints, and they are **cross-family**: `/api/get-result/{id}` and `/api/wait-for-result/{id}` serve any family's result, because IDs are self-describing — `TraceLinkType.fromId(id)` matches the ID prefix regardless of which start endpoint produced it. `ResultService` implements both operations against the two stores (in-flight futures and Redis): `getResult` returns empty while the request is in flight, and `waitForResult` blocks on the registered future rather than polling Redis. Unknown or expired IDs surface as 422 errors; a cached pipeline failure surfaces as a 500. The step-by-step execution and retrieval flows — including the exact wait budget behavior and the `202 Accepted` timeout outcome — are documented in [Pipeline execution](workflows/pipeline-execution.md) and [Result retrieval](workflows/result-retrieval.md); [Request IDs and result caching](concepts/request-ids-and-caching.md) covers the dedup/TTL semantics and [Response and error model](concepts/response-and-error-model.md) the exact status/message pairing.

## Shared execution machinery

All five controllers hand the prepared runner to the same execution path. Each family has exactly one `AbstractRunnerTLRService` subclass, and `runPipeline(runner, id, inputFiles)` makes the run-or-reuse decision in a fixed order:

1. **Durable store first, registry second.** A new run is dispatched only when the result is neither in Redis (`resultIsInDatabase`) nor currently executing (`resultIsOnItsWay`). The dispatch itself creates the future (`CompletableFuture.supplyAsync`) and then registers it under the request ID in `CurrentlyRunningRequestsRepository`; the check-then-act sequence is not atomic, so two concurrent first requests for a brand-new ID can each dispatch a run.
2. **Cached results short-circuit.** When the result is already stored, `runPipeline` returns the parsed cached payload directly and no run is dispatched — this is what makes re-POSTing a `/start` request cheap, and also why a cached failure is re-served instead of re-run.
3. **In-flight requests yield empty.** When the result is in flight, the method returns `Optional.empty()`, which the controller turns into the "result is being processed" response.

The async worker (`runPipelineAsync`) runs `runner.run()`, converts the `ArdocoResult` through the family's `convertResultToJsonString`, and stores the JSON string in Redis. Its `finally` block runs on both the success and failure paths and always removes the request from the in-flight registry and deletes the temp input files — so the registry never reports a finished run as running, and dispatched runs never leak temp files. A pipeline failure additionally stores an `"Error: "`-prefixed marker in Redis before rethrowing as `ArdocoException`. The full flow, wait budgets, and failure semantics are documented in [Pipeline execution](workflows/pipeline-execution.md).

```mermaid
flowchart TD
    START["runPipeline runner id inputFiles"] --> DB{"Result already in Redis"}
    DB -->|yes| CACHE["Return the parsed cached result"]
    DB -->|no| FLIGHT{"Result currently in flight"}
    FLIGHT -->|yes| EMPTY["Return an empty Optional"]
    FLIGHT -->|no| ASYNC["Dispatch CompletableFuture.supplyAsync and register the future"]
    ASYNC --> WORK["Worker runs the pipeline converts the result and saves to Redis"]
    WORK --> CLEAN["finally removeRequest and delete the temp input files"]
```

*The run-or-reuse decision in `AbstractRunnerTLRService.runPipeline`; the cleanup runs in the worker's `finally` block on both success and failure.*

## Input conventions

Across the domains, the API consistently expects:

- a `projectName` request parameter
- one or more multipart files (`inputText` and/or `inputArchitectureModel` and/or `inputCode`)
- `inputArchitectureModelFormat` — a `ModelFormat` enum value (e.g. `PCM`, `UML`) — wherever an architecture model is involved (ArCoTL, SWATTR, TransArC, and the inconsistency workflow)
- optional `additionalConfigs` JSON, parsed into a sorted map and passed to the runner; invalid JSON raises `FileConversionException`

`ModelFormatTypeConverter` (a Spring `Converter<String, ModelFormat>`) binds the format parameter directly to the `ModelFormat` enum; an unknown format name surfaces as an `IllegalArgumentException`. Code uploads are always interpreted as `CodeConfiguration.CodeConfigurationType.ACM_FILE`. The REST layer only validates that uploaded files are non-empty; the deeper format checks are left to the ArDoCo tooling itself.

Each family's controller converts the multipart uploads to temporary files, generates the request ID from the file contents, and then instantiates and configures the runner with a throwaway output directory (`Files.createTempDirectory("ardoco-<family>")`): `ardoco-sad-code`, `ardoco-sam-code`, `ardoco-sad-sam`, `ardoco-sad-sam-code`, and `ardoco-id` for the inconsistency workflow. Runner setup happening in the controller — before the service decides whether the run is even needed — is a documented trade-off; see [Architecture](architecture.md#runner-setup-happens-in-the-controllers-documented-trade-off).

```mermaid
flowchart TD
    F["Client picks a family"] --> C["Family controller: /api/ardocode, /api/arcotl, /api/swattr, /api/transarc, /api/find-inconsistencies"]
    C --> P["POST start or start-and-wait with multipart inputs"]
    P --> RUN["Controller instantiates the family runner"]
    RUN --> SVC["Family service converts the ArdocoResult to a family-specific payload"]
    SVC --> STORE["Result stored in Redis under the family ID prefix"]
    STORE --> RES["GET /api/get-result/{id} or /api/wait-for-result/{id} works for any family"]
```

*Every family follows the same controller-to-service-to-Redis flow; only the runner, the input set, and the payload shape differ.*

## Per-family payload shapes

Each family's service converts the runner output through `TraceLinkConverter` into the JSON payload stored in Redis and returned to clients:

| Family | Service | Converter method | Trace-link fields |
| --- | --- | --- | --- |
| ArDoCode (`SAD_CODE`) | `ArDoCodeService` | `convertListOfSadCodeTraceLinksToJsonString` | `sentenceNumber`, `codeElementId`, `codeElementName`; plus `modelElementId` and `modelElementName` on `TransitiveTraceLink` entries |
| ArCoTL (`SAM_CODE`) | `ArCoTLService` | `convertListOfSamCodeTraceLinksToJsonString` | `modelElementId`, `modelElementName`, `codeElementId`, `codeElementName` |
| SWATTR (`SAD_SAM`) | `SwattrService` | `convertListOfSadSamTraceLinksToJsonString` | `sentenceNumber`, `modelElementName`, `modelElementId` |
| Inconsistency (`SAD_SAM`) | `InconsistencyService` | `convertListOfSadSamTraceLinksToJsonString` + `InconsistencyConverter` | SWATTR trace-link shape plus a populated `inconsistencies` array |
| TransArC (`SAD_SAM_CODE`) | `TransArCService` | reuses the sad-code converter | same shape as `SAD_CODE` |

The converters operate on the current ArDoCo core API types — `TraceLink` over `SentenceEntity`, `ArchitectureEntity`, and `ModelEntity` from `edu.kit.kastel.mcse.ardoco.core.api` (the module builds against the `io.github.ardoco:parent` 2.3.0-SNAPSHOT dependency set) — and build the arrays with `tools.jackson` `JsonMapper.shared()`. Wherever an endpoint entity carries a type (`ArchitectureEntity`/`ModelEntity.getType()`), the emitted `modelElementName` is the entity name plus the type in parentheses, e.g. `Name (BasicComponent)`; on transitive sad-code links the same enrichment applies to the intermediate `ArchitectureEntity`. Inconsistency entries always carry `type` and `reason`. Full field semantics live in [Response and error model](concepts/response-and-error-model.md#per-family-payload-shapes).

`TransArCService` currently calls `result.getSadCodeTraceLinks()` and the sad-code converter, so `SAD_SAM_CODE` responses are keyed the same way as `SAD_CODE` ones — changing one converter silently changes two families' payloads.

## Naming notes

The repository contains multiple naming conventions that are useful to keep straight:

- **product names**: ArDoCo, ArDoCode, ArCoTL, SWATTR, TransArC
- **trace-link labels**: `SAD_CODE`, `SAM_CODE`, `SAD_SAM`, `SAD_SAM_CODE` (the `TraceLinkType` enum names)
- **ID prefixes**: `ardocodeResult`, `arcotlResult`, `swattrResult`, `transarcResult`, plus the derived `swattrResultInconsistency` for the inconsistency workflow
- **endpoint names** in the enum: `ardocode`, `arcotl`, `swattr`, `transarc`, `other` — these are what the controller tests use to build `/api/<endpointName>/start`
- **runner classes**: `Ardocode`, `Arcotl`, `Swattr`, `Transarc`, `InconsistencyDetection`
- **service bean names**: `sadCodeTLRService`, `ArCoTLService`, `swattrService`, `transArCService`, `InconsistencyService`
- **runner setup signatures and temp output dirs**: each family's `setUp` call and its `ardoco-<family>` temp directory prefix (`ardoco-sad-code`, `ardoco-sam-code`, `ardoco-sad-sam`, `ardoco-sad-sam-code`, `ardoco-id`) are documented in [ArDoCo runners integration](integrations/ardoco-runners.md); the TLR runners take `ArchitectureConfiguration`/`CodeConfiguration` objects while `InconsistencyDetection.setUp` takes the files and `ModelFormat` directly.

The drift is visible in several places: the TransArC runner class is `Transarc` while its controller and service are `TransArCController`/`TransArCService`; the ArDoCode runner is `Ardocode`; test class names (`ArDoCoForSadCodeControllerTest`, `ArDoCoForSadSamTLRControllerTest`, `ArDoCoForSadSamCodeControllerTest`) use different names than their controllers; and some Swagger annotations still say "ardoco-pipeline" or "Arcotl". When adding a family, prefer the current controller/service names in code and keep the `TraceLinkType` binding, ID prefix, and endpoint path consistent — the docs and source both show naming drift over time, so user-facing docs should be updated carefully.

## How to extend

Adding a new family means: a new `TraceLinkType` entry (label + ID prefix + endpoint name), a new controller extending `AbstractController` with `/start` and `/start-and-wait` handlers, a new `AbstractRunnerTLRService` subclass implementing `convertResultToJsonString`, and a controller test subclassing `AbstractTLRControllerTest` (which derives the endpoint paths from the `TraceLinkType` endpoint name). The shared `AbstractController`/`AbstractRunnerTLRService` machinery — the run-or-reuse decision described in [Shared execution machinery](#shared-execution-machinery), async execution, Redis storage, ID generation, and the cross-family retrieval endpoints — requires no changes.

## Related pages

- [Architecture](architecture.md) — layering, the request lifecycle, and the runner-setup trade-off
- [ArDoCo runners integration](integrations/ardoco-runners.md) — runner classes, their `setUp` signatures, ModelFormat conversion, and the throwaway temp directories
- [Pipeline execution](workflows/pipeline-execution.md) — what happens between a `/start` call and the runner running
- [Result retrieval](workflows/result-retrieval.md) — the retrieval endpoints, polling, and the wait budget in detail
- [Request IDs and result caching](concepts/request-ids-and-caching.md) — how family IDs are constructed and why they enable caching
- [Response and error model](concepts/response-and-error-model.md) — the envelope, the per-family payload shapes, and the status/message pairing
- [Testing](testing.md) — the per-family controller tests and what to run after changes

## Source references

- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/TraceLinkType.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCodeController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArCoTLController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/SwattrController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/TransArCController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/InconsistencyController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ResultController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractRunnerTLRService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ArDoCodeService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ArCoTLService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/SwattrService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/TransArCService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/InconsistencyService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ResultService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/TraceLinkConverter.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/InconsistencyConverter.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/ModelFormatTypeConverter.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractTLRControllerTest.java`
