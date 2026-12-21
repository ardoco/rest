---
type: Reference
title: Architecture
description: Layered controller, service, and repository design of the ArDoCo REST API, covering the AbstractController, AbstractService, and AbstractRunnerTLRService hierarchies, runner setup in controllers, application bootstrap with ApplicationConfig and WebConfig (model-format converter plus CORS for /api/**) and TomcatConfig (embedded-Tomcat connector locale cap), and the split between in-flight tracking and durable Redis storage.
tags: [architecture, layering, controller-service-repository, async-execution, redis, cors, tomcat, request-lifecycle]
openwiki_generated: true
verified:
  - by: openwiki/0.11.0
    at: 2026-12-21T14:27:59.704Z
sources:
  - id: openwiki-source-aed92bcc8ea721affa9f52be
    resource: repo://architecture_decisions.md
  - id: openwiki-source-23775c3de52f3ab95a13cb8b
    resource: repo://README.md
  - id: openwiki-source-176362edb7d4360cef66ced2
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/ArDoCoApiResult.java
  - id: openwiki-source-db53f3b7825ef9712a7964e1
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/ArdocoResultResponse.java
  - id: openwiki-source-4976334dfd87213f5f3393b2
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/ErrorResponse.java
  - id: openwiki-source-a420f4179889786e59957253
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractController.java
  - id: openwiki-source-973f8fea30d6b321ca0bc401
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCodeController.java
  - id: openwiki-source-8b2a97197949b86658884bf4
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ConfigurationProviderController.java
  - id: openwiki-source-f6d08ba0f56a1c951c2f706a
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/HealthController.java
  - id: openwiki-source-332d4cbd0bf8aa0bbfa82f6b
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/HomeController.java
  - id: openwiki-source-c909e387f9efb6c793afd176
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/InconsistencyController.java
  - id: openwiki-source-868d81e0a1f2a13b4e9c338d
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ResultController.java
  - id: openwiki-source-f5df1fa4999bf0efe9f01e6b
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/FileConverter.java
  - id: openwiki-source-98e8b8003b4c402c08f37fcd
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/ModelFormatTypeConverter.java
  - id: openwiki-source-1c5a7ae3754c990399f4ebd1
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/TraceLinkConverter.java
  - id: openwiki-source-5234cb96d26784ace8285f29
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/exception/GlobalExceptionHandler.java
  - id: openwiki-source-e88bcc81194c6ad9e9618bc0
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/messages/ResultMessages.java
  - id: openwiki-source-ce24a3eb91eb8aac24e67f44
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/CurrentlyRunningRequestsRepository.java
  - id: openwiki-source-3f48285a778da70bb8812331
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/DatabaseAccessor.java
  - id: openwiki-source-ca8e5b1237675b999fd9af3d
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/RedisAccessor.java
  - id: openwiki-source-fbe8e79a4110d3bef05db863
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractRunnerTLRService.java
  - id: openwiki-source-2984eaa5e09fa7135d8b477a
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractService.java
  - id: openwiki-source-c7cab41393f5428b55d377f6
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ConfigurationProviderService.java
  - id: openwiki-source-3157630af64e82df72dafabe
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/InconsistencyService.java
  - id: openwiki-source-dcb821af11b2c9f3ac31b92e
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ResultService.java
  - id: openwiki-source-da48cc21ffc5f8b3381f120c
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/SwattrService.java
  - id: openwiki-source-acbdf428d2e259e5081ff37f
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/TransArCService.java
  - id: openwiki-source-61ecae979de37af2235b7f98
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/util/HashGenerator.java
  - id: openwiki-source-bf5c518e98898c34abe35f38
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/ApplicationConfig.java
  - id: openwiki-source-b2cbaede3bd44199cffd04ad
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/ArDoCoRestApplication.java
  - id: openwiki-source-408357b8943152ab8104d7e7
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/TomcatConfig.java
  - id: openwiki-source-bd27e22b24a569b1300c8892
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfig.java
  - id: openwiki-source-c8948fffa3abb80f9c097fd5
    resource: repo://src/main/resources/application-local.properties
  - id: openwiki-source-ece093ad10b91f3da0b7e34f
    resource: repo://src/main/resources/application.properties
  - id: openwiki-source-38d559d093403a874d5a302e
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfigCorsTest.java
generated: { by: "openwiki/0.11.0", at: "2026-12-21T14:27:59.704Z" }
---

# Architecture

ArDoCo REST is a layered Spring Boot application built around a consistent controller → service → repository flow. Controllers own the HTTP boundary (multipart handling, request-ID generation, runner setup), runner-backed services own the dedup decision, asynchronous execution, and result conversion, and repositories provide two deliberately separate stores: volatile in-flight tracking and durable Redis persistence.

## Application bootstrap

`ArDoCoRestApplication` is annotated with `@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })`, `@EnableAsync`, and `@OpenAPIDefinition` metadata ("ARDoCo: Trace Link Recovery"). Excluding `DataSourceAutoConfiguration` means the application starts without any SQL datasource — all durable state lives in Redis (see [Redis persistence integration](integrations/redis.md)). `@EnableAsync` turns on Spring's async infrastructure at the application level, although the pipelines themselves are dispatched with `CompletableFuture.supplyAsync` inside `AbstractRunnerTLRService`, not through `@Async` handler methods.

`ApplicationConfig` declares `@EnableRedisRepositories` and defines the `LettuceConnectionFactory` and `RedisTemplate` beans from the `spring.data.redis.host` and `spring.data.redis.port` properties. `WebConfig` does two things: it registers `ModelFormatTypeConverter` as a Spring converter so the required `inputArchitectureModelFormat` request parameter binds directly to the `ModelFormat` enum — an unknown format name surfaces as an `IllegalArgumentException` ("Invalid architecture model type: …") that `GlobalExceptionHandler` maps to 422 — and it configures CORS for `/api/**` as described below. Default timings live in `application.properties`: `redis.time-to-live.hours=24` for stored results and `tlr.timeout.seconds=60` for bounded waits.

The third configuration class, `TomcatConfig`, shapes the embedded servlet container rather than the application context. It declares a `WebServerFactoryCustomizer<ConfigurableTomcatWebServerFactory>` bean that reads `server.tomcat.max-locale-count` (with an in-code `@Value` fallback of 20) and applies it as a connector customizer via `factory.addConnectorCustomizers(connector -> connector.setMaxLocaleCount(maxLocaleCount))`. This caps how many locales Tomcat parses from an incoming `Accept-Language` header — Tomcat's built-in default is 10, and the shipped `application.properties` raises it to 20 (`server.tomcat.max-locale-count=20`; no other profile overrides it) — bounding the per-request work spent on locale negotiation.

### CORS for /api/** browser clients

`WebConfig` reads the `cors.allowed-origins` property as a comma-separated list of origin **patterns**, trimming each entry and filtering out empty ones. When at least one entry remains, it registers a CORS mapping for `/api/**` with `allowedOriginPatterns(...)` — not plain origin matching — so wildcard patterns such as `https://*.ardoco.de` accept any subdomain (e.g. `https://tv.ardoco.de`) while rejecting lookalikes like `https://ardoco.de.evil.example` or `https://evilardoco.de`. The mapping allows only the methods `GET` and `POST` and sets `allowCredentials(false)`; when the list is empty, no CORS mapping is registered at all, so cross-origin browser calls are simply not answered with CORS headers.

The shipped default in `application.properties` is `https://ardoco.de,https://*.ardoco.de`, and the `local` profile extends that list with `http://localhost:3000` and `http://localhost:8000` for a locally served web frontend. Operators can override the property through the `CORS_ALLOWED_ORIGINS` environment variable (Spring relaxed binding).

`WebConfigCorsTest` pins this behavior down with MockMvc preflight (`OPTIONS` + `Origin` + `Access-Control-Request-Method`) requests against a dummy `/api/ardocode/start` controller: a preflight from an allowed origin is answered `200 OK` with `Access-Control-Allow-Origin` echoing the origin, `Access-Control-Allow-Methods: GET,POST`, and no `Access-Control-Allow-Credentials` header; a preflight from a foreign origin is rejected with `403 Forbidden` and no allow-origin header; a preflight requesting the disallowed method `DELETE` is likewise rejected; a subdomain matching the configured `https://*.ardoco.de` pattern is accepted on both preflight and actual POST, while lookalike origins are rejected; and with no origins configured, no `Access-Control-Allow-Origin` header is emitted at all. The suite details live in [Testing](testing.md).

## Layering overview

| Layer | Responsibility | Classes |
| --- | --- | --- |
| Controller | HTTP boundary, file conversion, request IDs, runner setup, response shaping | `AbstractController` plus the five family controllers, `ResultController`, `HomeController`, `HealthController`, `ConfigurationProviderController` |
| Service | dedup decision, async pipeline execution, result lookup/waiting, result conversion | `AbstractService`, `AbstractRunnerTLRService`, `ResultService`, five concrete runner services |
| Repository | in-flight tracking and durable key-value storage | `CurrentlyRunningRequestsRepository`, `DatabaseAccessor`, `RedisAccessor` |

## Controller layer

### AbstractController

`AbstractController` holds the constants for the shared multipart parameters (`projectName`, `inputText`, `inputArchitectureModel`, `inputArchitectureModelFormat`, `inputCode`, `additionalConfigs`), the `TraceLinkType` and the `AbstractRunnerTLRService` for its family, and autowired `ResultService` and Jackson `JsonMapper` beans. It provides the shared behavior all family controllers reuse:

- `handleRunPipeLineResult(runner, requestId, inputFiles)` calls `service.runPipeline(...)`. If no result came back it answers `200 OK` with the message "The result is being processed and can be queried using the id."; if a cached result was returned it answers `200 OK` with the payload and "The result is ready." Both outcomes are HTTP 200 — the ID is the contract for later polling.
- `handleRunPipelineAndWaitForResult(runner, requestId, inputFiles)` performs the same service call, then (when empty) blocks in `ResultService.waitForResult(requestId)`. It answers `200 OK` with the result when one arrives in time, otherwise `202 Accepted` with "The request timed out before the traceLinks could be retrieved. Please try querying only the result using the projectId."
- `generateRequestId(files, projectName)` builds the content-based request ID (see [Request IDs and result caching](concepts/request-ids-and-caching.md)).
- `parseAdditionalConfigs(additionalConfigsJson)` parses the optional JSON string into a sorted map (`TreeMap<String, String>`); invalid JSON raises `FileConversionException`.

### Runner setup happens in the controllers (documented trade-off)

Every start endpoint follows the same sequence inside the controller: convert the multipart uploads to local `File` objects, parse the optional config JSON, generate the request ID, and then **instantiate and configure the ArDoCo runner itself** — `new Ardocode(projectName)` plus `runner.setUp(...)` in `ArDoCodeController`, and equivalents in `ArCoTLController`, `SwattrController`, `TransArCController`, and `InconsistencyController`. The runner's required output directory is a throwaway temp directory (`Files.createTempDirectory("ardoco-...")`), because results are returned via the API rather than as output files.

This placement is a documented trade-off in [architecture_decisions.md](../architecture_decisions.md): the runner is set up in the controller *before* the service decides whether the run is even needed, so ArDoCo is partially invoked in the controller layer and the runner is always set up for the `runPipeline` methods — even when the result is already in the database and only needs to be read back. The alternative (setting the runner up in the service layer, after the cache check) was rejected because each runner's `setUp` method takes different parameters, so a unified service interface would require substantial generics complexity. Anyone refactoring the service layer must keep this in mind: moving the dedup check "earlier" means moving runner construction with it, or accepting that setup cost is paid on every request.

Only the direct interaction with ArDoCo is asynchronous; input conversion, hashing, and runner setup run synchronously in the request thread so clients get fast feedback when an input file is missing or empty. No file-type validation happens in the REST layer — that is delegated to ArDoCo itself; the API only rejects empty files.

### Runner families and endpoints

Each ArDoCo runner is represented by one controller with a `/start` and a `/start-and-wait` endpoint:

| Controller | Base path | `TraceLinkType` | Runner class | Required multipart inputs |
| --- | --- | --- | --- | --- |
| `ArDoCodeController` | `/api/ardocode` | `SAD_CODE` (`ardocodeResult`) | `Ardocode` | text, code |
| `ArCoTLController` | `/api/arcotl` | `SAM_CODE` (`arcotlResult`) | `Arcotl` | architecture model + format, code |
| `SwattrController` | `/api/swattr` | `SAD_SAM` (`swattrResult`) | `Swattr` | text, architecture model + format |
| `TransArCController` | `/api/transarc` | `SAD_SAM_CODE` (`transarcResult`) | `Transarc` | text, architecture model + format, code |
| `InconsistencyController` | `/api/find-inconsistencies` | `SAD_SAM` (`swattrResult`) | `InconsistencyDetection` | text, architecture model + format |

`InconsistencyController` overrides `generateRequestId` to produce `swattrResultInconsistency:<projectName><hash>` instead of the plain `swattrResult:` prefix, so inconsistency results are keyed separately from plain SWATTR results while reusing the same `TraceLinkType`.

### Retrieval and utility controllers

`ResultController` exposes `/api/get-result/{id}` and `/api/wait-for-result/{id}`. These endpoints are cross-family: because IDs embed the `TraceLinkType` prefix and `TraceLinkType.fromId` matches on that prefix, any family's result can be retrieved through these two endpoints regardless of which start endpoint produced it. Three auxiliary controllers complete the HTTP surface: `HomeController` redirects `/` to the Swagger UI, `HealthController` serves `/api/health` (a plain "OK" body, complemented by the actuator health endpoint), and `ConfigurationProviderController` serves `/api/configuration`, where `ConfigurationProviderService` delegates to `ConfigurationHelper.getDefaultConfigurationOptions()` from `edu.kit.kastel.mcse.ardoco.core.execution` and returns its sorted map of ArDoCo's default configuration keys and values — a map clients can feed back as `additionalConfigs`.

## Service layer

The services form a three-level inheritance structure: `AbstractService` is the root, `ResultService` and `AbstractRunnerTLRService` inherit from it, and each runner family has its own concrete subclass of `AbstractRunnerTLRService`.

### AbstractService

`AbstractService` owns the shared lookup logic against both stores:

- `resultIsInDatabase(id)` — durable-storage existence check via `DatabaseAccessor.keyExistsInDatabase`.
- `resultIsOnItsWay(id)` — in-flight check via `CurrentlyRunningRequestsRepository.containsRequest`.
- `getResultFromDatabase(id)` — throws `IllegalArgumentException` ("No result with key … found.") when the key is absent; throws `ArdocoException` when the stored value is `null` or starts with the `ERROR_PREFIX` (`"Error: "`); otherwise re-parses the stored JSON with the injected Jackson 3 `JsonMapper` (`jsonMapper.readTree`), manually extracting the `traceLinks` and `inconsistencies` fields into a new `ArDoCoApiResult` — a commented-out `readValue` deserialization of the whole DTO remains in the source. A parse failure is surfaced as an `ArdocoException`.

### AbstractRunnerTLRService

`AbstractRunnerTLRService` contains the pipeline-start logic:

- `runPipeline(runner, id, inputFiles)` starts a new run only when the result is neither already in Redis nor currently in flight. It wraps `runPipelineAsync` in a `CompletableFuture.supplyAsync` (ForkJoin common pool) and registers that future under the request ID in `CurrentlyRunningRequestsRepository`. When the result is already stored, it returns it directly; otherwise it returns `Optional.empty()`, which the controller turns into the "being processed" response. The check-then-act sequence is not atomic, so two concurrent first requests for the same brand-new ID can each dispatch a run before either future is registered.
- `runPipelineAsync(...)` runs `runner.run()`, converts the `ArdocoResult` via the abstract `convertResultToJsonString(result)`, and stores the raw JSON string with `databaseAccessor.saveResult(id, result.buildJsonString())`.
- On any exception it stores `ERROR_PREFIX + message` (i.e., a value beginning with `"Error: "`) in Redis and rethrows `ArdocoException`. A failed pipeline therefore leaves a retrievable error marker instead of a missing key — later `getResult` calls surface it as an `ArdocoException` (HTTP 500).
- A `finally` block always removes the in-flight entry and deletes all temporary input files, on both success and failure paths.

### ResultService

`ResultService` (not tied to a runner) implements result retrieval for all families:

- `getResult(id)` returns `Optional.empty()` while the request is still in flight — avoiding an unnecessary database call — and otherwise reads from Redis via `getResultFromDatabase`.
- `waitForResult(id)` blocks on the registered `CompletableFuture` with `future.get(secondsUntilTimeout, TimeUnit.SECONDS)` when the request is in flight. `secondsUntilTimeout` comes from `tlr.timeout.seconds` (60 seconds by default). A timeout yields `Optional.empty()` (→ `202 Accepted`); an execution or interruption error is rethrown as `ArdocoException`. When the request is no longer in flight it goes straight to the database, where an unknown ID raises `IllegalArgumentException`.

### Concrete runner services

`ArDoCodeService`, `ArCoTLService`, `SwattrService`, `TransArCService`, and `InconsistencyService` each implement `convertResultToJsonString`, converting the runner-specific trace links through `TraceLinkConverter` into the JSON payload stored in Redis. All of them store an empty `inconsistencies` array except `InconsistencyService`, which additionally converts `result.getAllInconsistencies()` through `InconsistencyConverter` and stores a populated inconsistencies array.

`TransArCService` reuses the sad-code conversion (it reads `result.getSadCodeTraceLinks()`), whose `TransitiveTraceLink` handling embeds the intermediate architecture model element: `TraceLinkConverter.convertListOfSadCodeTraceLinksToJsonString` always writes `sentenceNumber`, `codeElementId`, and `codeElementName`, and adds `modelElementId` and `modelElementName` (name plus type in parentheses when a type is present) only when the link is a `TransitiveTraceLink` whose first trace link's second endpoint is an `ArchitectureEntity` — this is how TransArC's transitive sad-sam-code links are represented. The converters (`TraceLinkConverter`, `InconsistencyConverter`, `FileConverter`, `ModelFormatTypeConverter`) live in the `api/converter` package beneath the controller and service layers; the JSON-conversion rationale is documented in [architecture_decisions.md](../architecture_decisions.md).

## Repository layer

The persistence boundary is split into two parts with different lifetimes:

### In-flight tracking: CurrentlyRunningRequestsRepository

`CurrentlyRunningRequestsRepository` is a singleton-scoped `@Repository` wrapping a `ConcurrentHashMap<String, CompletableFuture<ArDoCoApiResult>>` with `addRequest`, `getRequest`, `containsRequest`, and `removeRequest`. It is purely in-memory application state: registering the futures lets `getResult` avoid database calls for unfinished pipelines and lets `waitForResult` block on the future instead of polling Redis. The map is lost on restart, which is harmless because durable results live in Redis and unfinished pipelines die with the process.

### Durable storage: DatabaseAccessor and RedisAccessor

`DatabaseAccessor` is the interface (`saveResult`, `getResult`, `keyExistsInDatabase`, `deleteResult`) that decouples services from the concrete store so the database can be swapped. `RedisAccessor` is the only implementation, annotated `@Primary`, backed by a `RedisTemplate<String, String>`. It stores values as plain strings (raw JSON payloads or `"Error: "` messages) in a flat key-value table, sets each entry with a TTL taken from `redis.time-to-live.hours` (24 hours by default), and provides lookup, existence check, and deletion. See [Redis persistence integration](integrations/redis.md) for connection setup and operations.

## Request lifecycle

```mermaid
flowchart TD
    REQ["POST start or start-and-wait with multipart form"] --> CONV["Controller converts uploads to temp files in java.io.tmpdir"]
    CONV --> CFG["parseAdditionalConfigs reads optional JSON into a sorted map"]
    CFG --> ID["generateRequestId builds keyPrefix plus projectName and file hash"]
    ID --> SETUP["Controller instantiates and sets up the runner with a temp output directory"]
    SETUP --> SVC["AbstractRunnerTLRService.runPipeline checks both stores"]
    SVC --> CACHE{"Result already in Redis"}
    CACHE -->|yes| LOAD["getResultFromDatabase parses the stored JSON"]
    LOAD --> RESCACHED["200 response with the ready result"]
    CACHE -->|no| FLIGHT{"Request already in flight"}
    FLIGHT -->|yes| RESP["200 response saying the result is being processed"]
    FLIGHT -->|no| START["Dispatch runPipelineAsync via CompletableFuture.supplyAsync"]
    START --> RESP
    START -.->|asynchronous| RUN["runner.run produces the ArdocoResult"]
    RUN --> CONVERT["Service converts trace links into ArDoCoApiResult"]
    CONVERT --> SAVE["saveResult stores the raw JSON string in Redis with a 24h TTL"]
    RUN -->|on error| ERRSAVE["saveResult stores an Error prefixed message in Redis"]
    ERRSAVE --> CLEAN["finally removes the in-flight entry and deletes the temp files"]
    SAVE --> CLEAN
    RESP --> POLL["Client later queries get-result or wait-for-result"]
    RESCACHED --> DONE["Client has the result"]
    POLL --> WAIT["ResultService answers 200 when ready or 202 Accepted after the 60s timeout"]
    WAIT --> DONE
```

*Request lifecycle of a pipeline-start call through controller, service, and Redis.*

A typical "start pipeline" request therefore moves through: multipart reception → temp-file conversion → ID generation → runner setup → dedup check against Redis and the in-flight registry → asynchronous `runner.run()` → JSON conversion → Redis save → in-flight removal and temp-file deletion. The `start-and-wait` endpoints use the identical setup and then wait for a bounded time before answering `202 Accepted` if the result is still unavailable. Detailed step-by-step behavior lives in [Workflow: pipeline execution](workflows/pipeline-execution.md) and [Workflow: result retrieval and waiting](workflows/result-retrieval.md).

## Request IDs and caching

Request IDs are `traceLinkType.getKeyPrefix() + ":" + projectName + <hash>` where the hash is a `UUID.nameUUIDFromBytes` (MD5-based name UUID) over the concatenated bytes of all input files, produced by `HashGenerator`. Only files, project name, and trace-link type feed the hash — the `additionalConfigs` JSON deliberately does not, so requests that differ only in configuration collide on the same ID and reuse the cached result. This is documented as a known limitation that may be revisited. Because entries expire after 24 hours and the hash space is large enough, collisions among live entries are practically impossible, which makes content-based key reuse safe. See [Request IDs and result caching](concepts/request-ids-and-caching.md) for client-facing consequences.

## Response and error model

Successful responses use the `ArdocoResultResponse` envelope with `requestId`, `status` (serialized as the HTTP status name), a human-readable `message`, `traceLinkType` (derived from the request ID via `TraceLinkType.fromId`), and the optional `result` payload. `ArDoCoApiResult` carries `traceLinks` and `inconsistencies` as `@JsonRawValue` raw JSON strings; `buildJsonString()` defines the exact payload shape stored in Redis, and `AbstractService` re-parses that same shape on retrieval, so the stored and response shapes must stay in sync.

Errors use the `ErrorResponse` shape (timestamp, status, message), produced centrally by `GlobalExceptionHandler`:

| Exception | HTTP status |
| --- | --- |
| `FileNotFoundException` (empty file) | 422 Unprocessable Content |
| `FileConversionException` (conversion / invalid config JSON) | 422 Unprocessable Content |
| `IllegalArgumentException` (unknown result ID, invalid model format) | 422 Unprocessable Content |
| `ArdocoException` (pipeline failure, stored error marker, wait failure) | 500 Internal Server Error |
| `TimeoutException` (custom runtime exception) | 408 Request Timeout |
| any other `Exception` | 500 Internal Server Error |

See [Workflow: result retrieval and waiting](workflows/result-retrieval.md) for how clients experience these paths.

## Operational behavior

- `/` redirects to the Swagger UI.
- OpenAPI metadata is declared on the main application class.
- Async execution is enabled at the application level; pipeline dispatch uses `CompletableFuture.supplyAsync`.
- DataSource auto-configuration is excluded, matching the Redis-backed architecture.
- Stored results have a 24-hour TTL (`redis.time-to-live.hours`), and result waits time out after `tlr.timeout.seconds` (60 s).
- CORS for `/api/**` is opt-in through `cors.allowed-origins`, a comma-separated list of origin **patterns** (e.g. `https://*.ardoco.de`; default `https://ardoco.de,https://*.ardoco.de`; GET and POST only, no credentials); an empty list disables CORS entirely.
- The embedded Tomcat connector parses at most `server.tomcat.max-locale-count` locales per `Accept-Language` header (20 by default, raised from Tomcat's built-in 10) via the `TomcatConfig` customizer.
- `/api/health` and `/actuator/health` serve as health checks.

## Key source files

- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/ArDoCoRestApplication.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/ApplicationConfig.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfig.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/TomcatConfig.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ResultController.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractRunnerTLRService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ResultService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/CurrentlyRunningRequestsRepository.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/DatabaseAccessor.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/RedisAccessor.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/exception/GlobalExceptionHandler.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfigCorsTest.java`
- `architecture_decisions.md`
