---
type: "Reference"
title: "Testing"
description: "What the ArDoCo REST test suites cover and what to run after a change: the Testcontainers-based controller integration tests per runner family (AbstractTLRControllerTest plus subclasses), the six-test WebConfigCorsTest MockMvc CORS suite with subdomain-pattern and lookalike-origin tests, the ConfigurationProviderServiceTest unit test guarding /api/configuration, the RedisAccessor container tests, the utility unit tests, the ArchUnit ArchitectureTest rule, and the change-sensitive areas."
tags: [testing, testcontainers, controller-integration-tests, redis, cors, mockmvc, archunit, junit, ci, mvn-verify, unit-tests]
openwiki_generated: true
sources:
  - id: openwiki-source-164e2da859b5277df81c7d94
    resource: repo://.github/workflows/ci.yml
  - id: openwiki-source-2355f81d7cf522f8dbdaabd4
    resource: repo://pom.xml
  - id: openwiki-source-176362edb7d4360cef66ced2
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/ArDoCoApiResult.java
  - id: openwiki-source-8b2a97197949b86658884bf4
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ConfigurationProviderController.java
  - id: openwiki-source-f5df1fa4999bf0efe9f01e6b
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/FileConverter.java
  - id: openwiki-source-fbe8e79a4110d3bef05db863
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractRunnerTLRService.java
  - id: openwiki-source-c7cab41393f5428b55d377f6
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ConfigurationProviderService.java
  - id: openwiki-source-dcb821af11b2c9f3ac31b92e
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ResultService.java
  - id: openwiki-source-408357b8943152ab8104d7e7
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/TomcatConfig.java
  - id: openwiki-source-bd27e22b24a569b1300c8892
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfig.java
  - id: openwiki-source-ece093ad10b91f3da0b7e34f
    resource: repo://src/main/resources/application.properties
  - id: openwiki-source-0ead47b845f38f77026ad2b9
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractTLRControllerTest.java
  - id: openwiki-source-c71470a540c52c842bbad746
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArCoTLControllerTest.java
  - id: openwiki-source-833316eb38fa349072572fb5
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCoForSadCodeControllerTest.java
  - id: openwiki-source-afbc8fe03b772afdcb77babf
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCoForSadSamCodeControllerTest.java
  - id: openwiki-source-042c8e5e0935e0174006d660
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCoForSadSamTLRControllerTest.java
  - id: openwiki-source-29fe5b299f3263690c3dbcf3
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/RedisConnectionTest.java
  - id: openwiki-source-aab2fc0e6731c8d40d1066a3
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/RedisRealConnectionTest.java
  - id: openwiki-source-6a5bbd855283885f6ff02dc6
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/RedisAccessorTest.java
  - id: openwiki-source-55bf7b5d71af758acd5cf9f7
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ConfigurationProviderServiceTest.java
  - id: openwiki-source-130b4ea8a24dc8cae6da573e
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/util/FileConverterTest.java
  - id: openwiki-source-98c9d25902f6849f198cc616
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/util/HashGeneratorTest.java
  - id: openwiki-source-142e35243bd13a1768eba138
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/util/TraceLinkConverterTest.java
  - id: openwiki-source-aabf02743c3fb4aa40b7703f
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/ArchitectureTest.java
  - id: openwiki-source-38d559d093403a874d5a302e
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfigCorsTest.java
  - id: openwiki-source-6fc097e625e36feff88bdf6a
    resource: repo://src/test/java/testUtil/TestUtils.java
  - id: openwiki-source-1805edcac6becffbe1030f2a
    resource: repo://src/test/resources/bigBlueButton/bbb.repository
  - id: openwiki-source-fe6ea4bbcfa4165dae50b647
    resource: repo://src/test/resources/bigBlueButton/bigbluebutton.txt
generated: { by: "openwiki/0.11.0", at: "2026-12-21T14:27:59.704Z" }
verified:
  - by: openwiki/0.11.0
    at: 2026-12-21T14:27:59.704Z
---

# Testing

The test tree of ArDoCo REST is small but deliberate: it combines full-stack controller integration tests against a real Redis container, a repository test for the Redis accessor, a lightweight MockMvc suite for the CORS configuration, a plain unit test for the configuration provider, focused unit tests for the conversion utilities, and one ArchUnit rule that constrains the logging setup. Because the application's behavior is mostly request shaping, runner setup, asynchronous execution, Redis persistence, and response status selection, the tests are integration-heavy rather than mock-heavy — the controller tests run the actual ArDoCo runners against real project artifacts.

## Test organization

All tests live under `src/test/java` in two roots:

- `edu.kit.kastel.mcse.ardoco.tlr.rest` — the controller tests (`AbstractTLRControllerTest` plus four subclasses), the configuration-provider test (`ConfigurationProviderServiceTest`), the Redis tests (`RedisAccessorTest`, `RedisConnectionTest`, `RedisRealConnectionTest`), the utility tests (`FileConverterTest`, `HashGeneratorTest`, `TraceLinkConverterTest`), the CORS suite `WebConfigCorsTest`, and `ArchitectureTest`.
- `testUtil` — `TestUtils`, a shared helper class for the controller tests.

This matches the current tree: `ArchitectureTest` and `WebConfigCorsTest` sit directly in `.../tlr/rest`, `ConfigurationProviderServiceTest` in `.../rest/api/service`, the controller tests in `.../rest/api/controller`, `RedisAccessorTest` in `.../rest/api/repository`, `RedisConnectionTest`/`RedisRealConnectionTest` in `.../rest/api`, and the three utility tests in `.../rest/api/util`.

```mermaid
flowchart TD
    BASE["AbstractTLRControllerTest - Testcontainers base class, derives endpoint paths from TraceLinkType"] --> ARCOTL["ArCoTLControllerTest - SAM_CODE, api/arcotl"]
    BASE --> ARDOC["ArDoCoForSadCodeControllerTest - SAD_CODE, api/ardocode"]
    BASE --> SADSAM["ArDoCoForSadSamTLRControllerTest - SAD_SAM, api/swattr"]
    BASE --> SADSAMCODE["ArDoCoForSadSamCodeControllerTest - SAD_SAM_CODE, api/transarc"]
    BASE --> TT["testUtil.TestUtils - shared status and message assertions"]
    BASE --> RA["RedisAccessor - injected to assert database state and clean up"]
```

*One abstract base class plus four per-family subclasses; `testUtil.TestUtils` holds the shared assertions, and the injected `RedisAccessor` doubles as a test oracle.*

Note the naming drift: the test class names (`ArDoCoForSadCodeControllerTest`, `ArDoCoForSadSamTLRControllerTest`, `ArDoCoForSadSamCodeControllerTest`) do not match the controller names (`ArDoCodeController`, `SwattrController`, `TransArCController`); see [Domains](domains.md#naming-notes) for the full mapping.

## The Testcontainers Redis pattern

The controller tests and `RedisAccessorTest` are `@SpringBootTest` classes that need a real Redis. They follow a common pattern instead of mocking the store:

1. A `@BeforeAll` method starts a `GenericContainer` of `redis:7.0-alpine` with exposed port 6379 (`RedisAccessorTest` additionally stops the container in `@AfterAll`).
2. The mapped host/port are injected via `System.setProperty("spring.data.redis.host", ...)` and `System.setProperty("spring.data.redis.port", ...)`, so the `LettuceConnectionFactory` in `ApplicationConfig` — which reads exactly those properties — connects to the container instead of a profile-configured host (`RedisAccessorTest` also sets the same pair via `@DynamicPropertySource`).
3. `AbstractTLRControllerTest` starts the application with `@SpringBootTest(classes = ArDoCoRestApplication.class, webEnvironment = RANDOM_PORT)` and exercises it through `TestRestTemplate` against `http://localhost:<port>`.

```java
redis = new GenericContainer<>(DockerImageName.parse("redis:7.0-alpine")).withExposedPorts(6379);
redis.start();
System.setProperty("spring.data.redis.host", redis.getHost());
System.setProperty("spring.data.redis.port", redis.getMappedPort(6379).toString());
```

The comment in `AbstractTLRControllerTest` shows a commented-out alternative using `@Container`, `@ServiceConnection`, and `@DynamicPropertySource`; the active approach instead starts the container manually in the inherited static `@BeforeAll`. Because that `@BeforeAll` runs once per concrete subclass, every controller test class provisions its own container and repoints the JVM-wide `spring.data.redis.*` system properties at it — the controller tests never stop their containers explicitly, whereas `RedisAccessorTest` stops its container in `@AfterAll`. `RedisAccessorTest` combines both mechanisms (`System.setProperty` plus `@DynamicPropertySource`).

Because every Redis-backed test class provisions its own container, the suite requires a working local Docker daemon (or a remote Docker host), but it does **not** depend on the CI `redis` service container. The CI workflow (`.github/workflows/ci.yml`) runs `mvn verify` on `ubuntu-latest` with Java 21 and `SPRING_PROFILES_ACTIVE=docker`, and declares a `redis` service container published on port 6379 — the Testcontainers-based tests override the Redis host/port dynamically, so they bypass that service container. The Maven Failsafe plugin is bound to the `integration-test` and `verify` goals, so the full suite runs as part of the `mvn verify` lifecycle.

## Controller integration tests

### AbstractTLRControllerTest

`AbstractTLRControllerTest` is the abstract base class. It fixes the retrieval endpoints (`/api/get-result/{id}` and `/api/wait-for-result/{id}`) and derives the family endpoints from the `TraceLinkType` passed to the constructor: `/api/<endpointName>/start` and `/api/<endpointName>/start-and-wait` (e.g. `SAM_CODE` → `arcotl` → `/api/arcotl/start`). It injects the `RedisAccessor` and provides `resultIsInDatabase(id)` / `resultIsNotInDatabase(id)` assertions against the real Redis key space.

The main flow, `runPipeline_start_and_getResult`, drives the full lifecycle end to end:

```mermaid
flowchart TD
    S["startNewPipeline_test: POST the family start endpoint"] --> G1["tryGetResultWhenNotReady_test: get-result returns 202 and key absent"]
    G1 --> W["waitForResultUntilReady_test: poll wait-for-result until 200"]
    W --> R["getResult_hasResult_test: get-result returns 200 with payload and key present"]
    R --> D1["runPipeLineDirectlyHasResult_test: start returns the cached result"]
    D1 --> D2["runPipeLineAndWaitDirectlyHasResult_test: start-and-wait returns the cached result"]
    D2 --> C["cleanup: redisAccessor.deleteResult"]
```

*The start → poll → retrieve lifecycle asserted by `runPipeline_start_and_getResult`, ending with Redis cleanup.*

This asserts the dedup behavior of the API directly: re-running `start` and `start-and-wait` with the same inputs must return the cached result (HTTP 200 with `RESULT_IS_READY`) instead of dispatching a new pipeline, because the content-based request ID is unchanged. The test also asserts the key's absence in Redis before the pipeline finishes and its presence afterwards, tying the API response contract to the actual database state. `test_runPipelineAndWaitForResult_helper` accepts two legal outcomes for a fresh `start-and-wait` call: HTTP 200 with a ready result already in the database, or HTTP 202 with the `REQUEST_TIMED_OUT_START_AND_WAIT` message (the wait budget is `tlr.timeout.seconds`, 60 s) — in the latter case the test then polls `wait-for-result` until ready.

Each subclass supplies one abstract hook: `prepareRequestEntityForEmptyFileTest(projectName)` builds the multipart request for the empty-file rejection test (emptied text for sad-code/sad-sam/sad-sam-code; emptied architecture model for ArCoTL).

### Subclass → family mapping

| Test class | `TraceLinkType` | Endpoint | Controller | Required multipart inputs |
| --- | --- | --- | --- | --- |
| `ArDoCoForSadCodeControllerTest` | `SAD_CODE` | `/api/ardocode` | `ArDoCodeController` | `inputText`, `inputCode` |
| `ArCoTLControllerTest` | `SAM_CODE` | `/api/arcotl` | `ArCoTLController` | `inputArchitectureModel`, `inputArchitectureModelFormat`, `inputCode` |
| `ArDoCoForSadSamTLRControllerTest` | `SAD_SAM` | `/api/swattr` | `SwattrController` | `inputText`, `inputArchitectureModel`, `inputArchitectureModelFormat` |
| `ArDoCoForSadSamCodeControllerTest` | `SAD_SAM_CODE` | `/api/transarc` | `TransArCController` | `inputText`, `inputArchitectureModel`, `inputArchitectureModelFormat`, `inputCode` |

There is **no controller test** for the `InconsistencyController` (`/api/find-inconsistencies`) — the inconsistency workflow has no dedicated test class — and none for `ConfigurationProviderController` either; the configuration endpoint is guarded only by the plain `ConfigurationProviderServiceTest` (see below), which bypasses the web layer entirely. The subclasses build their requests with real `bigBlueButton` fixtures from `src/test/resources/bigBlueButton/` (`bigbluebutton.txt`, `codeModel.acm`, `bbb.repository` for PCM, `bbb.uml` for UML), so they exercise the actual `ModelFormat` binding and the actual ArDoCo runner setup, not mocked runners. The three architecture-model families (ArCoTL, SWATTR/sad-sam, and sad-sam-code) are each tested against both `ModelFormat.UML` and `ModelFormat.PCM`.

The subclass test methods carry `@Timeout(value = 3, unit = TimeUnit.MINUTES)` — the shared `runPipeline_start_and_getResult` helper in the base class is itself annotated with a 6-minute timeout, and in `ArDoCoForSadSamCodeControllerTest` three of the four tests use 6 minutes (both PCM variants and the UML start-and-wait variant; only the UML start test keeps 3 minutes), reflecting the heavier TransArC pipeline.

### Error paths

`AbstractTLRControllerTest` pins the two central rejection paths, via `TestUtils`:

- `testRetrievingResultForInvalidId` — querying `/api/get-result/{id}` and `/api/wait-for-result/{id}` with an unknown ID must both return `422 UNPROCESSABLE_CONTENT` with an `ErrorResponse` body.
- `testHandleEmptyFile` — posting an empty file (from `src/test/resources/emptyFile.txt`) to both `/start` and `/start-and-wait` must return `422 UNPROCESSABLE_CONTENT` with a `timestamp` present.

Each subclass then supplies its own empty-file fixture: the sad-code test empties the text, the ArCoTL test empties the architecture model, the sad-sam test empties the text, and the sad-sam-code test empties the text — i.e., each family's empty-file rejection is exercised on the input that family requires.

### testUtil.TestUtils

`TestUtils` is the assertion backbone of the controller tests. It:

- builds a multipart request for the bigBlueButton text + code fixture;
- parses a `ResponseEntity<String>` into an `ArdocoResultResponse` using Jackson 3 (`tools.jackson.databind.json.JsonMapper.shared()`), reading `requestId`, `message`, `status`, and `traceLinkType`, and copying the `traceLinks`/`inconsistencies` nodes out of the nested `result` object as raw JSON strings (defaulting to `"[]"` when absent) to reconstruct the `ArDoCoApiResult` payload;
- asserts the exact status/message/traceLinkType pairings for every flow using the `ResultMessages` constants: fresh start (`RESULT_IS_BEING_PROCESSED`), cached start (`RESULT_IS_READY`), not-ready get (`RESULT_NOT_READY` on `ACCEPTED`), ready get (`RESULT_IS_READY` on `OK`), timed-out wait (`REQUEST_TIMED_OUT`), ready wait (`RESULT_IS_READY`), and `start-and-wait` timeout (`REQUEST_TIMED_OUT_START_AND_WAIT`).

Because every pairing is asserted explicitly, changing a message constant, a status pairing, or the `traceLinkType` derivation breaks the build — the response model is pinned by these tests. Two helpers in `TestUtils` are currently dead code: `testStartPipeline_new` and the parameterless `setUpRequestParamToStartPipelineBBB()` are defined but never called by any test. The response model itself is documented in [Response and error model](concepts/response-and-error-model.md).

## CORS tests

### WebConfigCorsTest

`WebConfigCorsTest` (in `.../tlr/rest`, next to `ArchitectureTest`) pins the CORS contract of [WebConfig](architecture.md) without a Spring Boot server, a Redis, or Testcontainers. It builds an `AnnotationConfigWebApplicationContext` with `@EnableWebMvc`, applies the `cors.allowed-origins` property through `TestPropertyValues`, and registers three beans: the production `WebConfig`, the `ModelFormatTypeConverter`, and a private `DummyController` mapped at `/api/ardocode/start` with a single `POST` handler. `MockMvcBuilders.webAppContextSetup` then drives raw `MockMvc` requests against that minimal context — including the `OPTIONS` preflight requests a browser would send. The class runs with `@TestInstance(TestInstance.Lifecycle.PER_CLASS)`, so each `@Test` method builds its own `MockMvc` via the shared `createMockMvc(origins)` helper with the origin list it needs.

Six tests pin the CORS contract of the `/api/**` mapping:

- `preflightFromAllowedOriginIsAccepted` — an `OPTIONS` preflight with `Access-Control-Request-Method: POST` from the configured origin `https://ardoco.de` returns **200** with `Access-Control-Allow-Origin` echoing the origin, `Access-Control-Allow-Methods: GET,POST`, and **no** `Access-Control-Allow-Credentials` header.
- `preflightFromForeignOriginIsRejected` — a preflight from a foreign origin (`https://evil.example`) returns **403 Forbidden** with no `Access-Control-Allow-Origin` header.
- `requestFromSubdomainMatchingPatternIsAccepted` — with the origin list `https://ardoco.de,https://*.ardoco.de`, a preflight **and** an actual `POST` from the matching subdomain origin `https://tv.ardoco.de` both return **200** with `Access-Control-Allow-Origin` echoing `https://tv.ardoco.de` (the concrete origin, not the `https://*.ardoco.de` pattern).
- `lookalikeOfSubdomainPatternIsRejected` — with the same pattern list, lookalike origins `https://ardoco.de.evil.example` and `https://evilardoco.de` are each rejected with **403**, pinning that the `*` wildcard only matches the subdomain position (`*.ardoco.de` does not match `evilardoco.de` or `ardoco.de.evil.example`).
- `preflightWithDisallowedMethodIsRejected` — a preflight requesting **DELETE** from an allowed origin is rejected with **403** (only `GET` and `POST` are registered in `WebConfig`).
- `noOriginsConfiguredDisablesCors` — with `cors.allowed-origins` set to the empty string, `WebConfig` registers no CORS mapping at all, so even a preflight from an allowed origin is answered without any `Access-Control-Allow-Origin` header.

The subdomain tests exist because `WebConfig` registers the mapping with `allowedOriginPatterns(...)` (constructor-injected from `cors.allowed-origins`, entries trimmed and empties dropped), not `allowedOrigins(...)` — so pattern entries like `https://*.ardoco.de` match exactly one subdomain position, and the shipped default in `application.properties` is `https://ardoco.de,https://*.ardoco.de`.

Because it never boots `ArDoCoRestApplication` and never starts a container, the suite runs in the same `mvn verify` lifecycle **without Docker**, and it is the fastest guard for changes to `WebConfig`'s `addCorsMappings`/`addFormatters` wiring. The operational side of the CORS property (defaults, profile overrides, `CORS_ALLOWED_ORIGINS`) is documented in [Operations](operations.md).

## Configuration-provider test

`ConfigurationProviderServiceTest` (`.../rest/api/service/ConfigurationProviderServiceTest.java`) is a plain JUnit test with no Spring context, no web server, and no container: it instantiates `new ConfigurationProviderService()` directly and calls `getDefaultConfiguration()`, asserting via `assertDoesNotThrow` that the call succeeds and via `assertFalse` that the returned map is **not empty** (each entry is also printed to stdout). The service itself is a thin wrapper — `getDefaultConfiguration()` delegates to `ConfigurationHelper.getDefaultConfigurationOptions()` from the ArDoCo `common` library and casts the result to a sorted map — so the test is really the guard for the real dependency wiring: [ConfigurationProviderController](../src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ConfigurationProviderController.java#L38-L43) exposes it at `GET /api/configuration` and returns the map as the response body, with no controller-level test of its own. It runs in seconds and needs neither Docker nor Redis; it is the guard to run whenever the ArDoCo `ConfigurationHelper` dependency or the service changes.

## Redis tests

`RedisAccessorTest` (`@SpringBootTest`) verifies the accessor semantics against the real Redis container:

- save-then-get round-trip with the id echoed back by `saveResult`;
- `keyExistsInDatabase` turning true after a save and `false` for unknown keys;
- `getResult` returning `null` for unknown keys;
- saving under an existing key overwriting the value;
- a `null` key raising `IllegalArgumentException` (thrown by the Redis template).

The details of `RedisAccessor` and its TTL behavior are documented in [Redis persistence integration](integrations/redis.md).

`RedisConnectionTest` and `RedisRealConnectionTest` exist but their bodies are **entirely commented out** — they are empty shells that provide no active coverage. Do not treat them as guards for the Redis connection; the live connection is exercised by `RedisAccessorTest` and the controller tests.

## Utility tests

The three utility tests pin the conversions that sit between the HTTP layer and the runner/Redis:

- **`FileConverterTest`** (uses `@TempDir` and `MockMultipartFile`): verifies `convertFilesToByte` concatenates the raw bytes of all files in list order (the byte stream that feeds the request-ID hash); that an empty file list throws `FileNotFoundException` with `"File list is empty"`; that an empty multipart upload throws `FileNotFoundException` with `"The file with name testfile.txt is empty."`; and that a `transferTo` failure throws `FileConversionException` with `"Error occurred while transferring the MultipartFile to File"`. It also verifies `convertMultipartFileToFile` round-trips the upload into a file of the same original name in the temporary directory.
- **`HashGeneratorTest`**: verifies identical file contents produce identical hashes, that a multi-file hash differs from the single-file hash of the same content, that different content produces different hashes, and that empty file lists (`FileNotFoundException`) and unreadable files (`FileConversionException`) raise the expected exceptions. This is the direct guard for the hash part of request-ID generation; see [Request IDs and result caching](concepts/request-ids-and-caching.md).
- **`TraceLinkConverterTest`**: a single test (`testConvertListOfTraceLinksToJSONString_withEmptyListSamSad`) that converts an empty Eclipse Collections `ImmutableList` through `TraceLinkConverter.convertListOfSadCodeTraceLinksToJsonString` and asserts the output is exactly `"[]"` — the minimum shape the `@JsonRawValue` contract of `ArDoCoApiResult` relies on. (The converter's per-family payload shapes are documented in [Response and error model](concepts/response-and-error-model.md).)

## Architecture constraints

`ArchitectureTest` (`src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/ArchitectureTest.java`) analyzes the `edu.kit.kastel.mcse.ardoco.tlr.rest` package with ArchUnit and enforces one rule:

```java
@ArchTest
static ArchRule disallowLog4j = noClasses().that()
        .haveNameNotMatching(ArchitectureTest.class.getName())
        .should()
        .dependOnClassesThat()
        .haveFullyQualifiedName(LogManager.class.getName())
        .orShould()
        .dependOnClassesThat()
        .haveFullyQualifiedName(Logger.class.getName());
```

In other words: **no class in the application may depend on Log4j classes (`org.apache.logging.log4j.LogManager` or `org.apache.logging.log4j.Logger`), except `ArchitectureTest` itself** — which imports Log4j classes precisely to reference them in the rule. New code must log through SLF4J (`org.slf4j.Logger` / `LoggerFactory`), which is what the production code uses. Adding a `log4j` import anywhere outside `ArchitectureTest` will fail the build. The ArchUnit dependency is not declared in the module POM; it comes through the `io.github.ardoco:parent` dependency chain.

## Untested production configuration

`TomcatConfig` (`.../tlr/rest/TomcatConfig.java`) registers a `WebServerFactoryCustomizer` that caps the number of locales Tomcat parses from an `Accept-Language` header via `connector.setMaxLocaleCount(...)`, with the value coming from `server.tomcat.max-locale-count` (default `20`, matching the value pinned in `application.properties`; Tomcat's own default is 10). **No test covers this.** The customizer is exercised implicitly whenever any `@SpringBootTest` boots the application — it applies while the embedded Tomcat starts — but no assertion exists on the locale cap itself: the cap is configuration-only and currently unasserted. If you change `TomcatConfig` or the property, there is no dedicated guard; a regression would only surface at runtime, e.g. in how content negotiation or error responses localize.

## Test dependencies (pom.xml)

The module POM (`pom.xml`) sits on parent `io.github.ardoco:parent` `2.3.0-SNAPSHOT` and imports the `spring-boot-dependencies` BOM `4.1.2` in its own `dependencyManagement` (line 24–30), so the test stack is mostly version-managed by that BOM rather than by the parent POM:

- `spring-boot-resttestclient` (test scope) provides `org.springframework.boot.resttestclient.TestRestTemplate`, which `AbstractTLRControllerTest` uses to drive the running application; `spring-boot-restclient` is also declared with test scope.
- JUnit Jupiter is pinned to 6.0.3 via a `<junit.version>6.0.3</junit.version>` property whose comment notes it overrides the parent POM's JUnit version with Spring Boot 4.0.6's version, plus explicit `junit-jupiter-api`, `junit-jupiter-engine`, and `junit-jupiter-params` test-scope declarations, alongside the version-managed `junit-jupiter` aggregate.
- `spring-boot-starter-test` (test scope) supplies Mockito (used by `FileConverterTest`) and the Spring test utilities (`@SpringBootTest`, `@LocalServerPort`, `@DynamicPropertySource`, `MockMultipartFile`).
- `testcontainers` and `testcontainers-junit-jupiter` back the `GenericContainer` Redis containers.
- The Redis connection itself uses `spring-boot-starter-data-redis` (Lettuce); the `jedis` client (8.0.2) is declared as a production dependency, not a test-only one.

The Failsafe plugin binding (integration-test + verify) and the Spring Boot repackage configuration are in the POM's build section, so `mvn verify` covers unit and integration tests in one lifecycle.

## What to run after changes

When changing controllers, services, result handling, or repositories, prioritize the affected classes plus the shared tests they rely on:

- the relevant controller test subclass (`ArCoTLControllerTest`, `ArDoCoForSadCodeControllerTest`, `ArDoCoForSadSamTLRControllerTest`, or `ArDoCoForSadSamCodeControllerTest`) — or all of them, since `AbstractTLRControllerTest` changes affect every family;
- `WebConfigCorsTest` when touching `WebConfig` (CORS mapping or converter registration), `ModelFormatTypeConverter`, or the `cors.allowed-origins` property — it needs no Docker and runs in seconds;
- `ConfigurationProviderServiceTest` when touching `ConfigurationProviderService` or anything it reaches into (the ArDoCo `ConfigurationHelper` dependency) — no Spring context and no Docker needed;
- `RedisAccessorTest` when touching `RedisAccessor`, `DatabaseAccessor`, or the Redis configuration;
- `HashGeneratorTest` and `FileConverterTest` when touching request-ID generation or file conversion;
- `TraceLinkConverterTest` when touching the converter output shapes;
- `ArchitectureTest` when touching imports or the logging setup.

For broader changes, run the full Maven verification lifecycle: `mvn verify`, the same command CI uses. The integration tests require a Docker daemon (or a remote Testcontainers host) and each controller test spins up its own Redis container, so full-suite runs are relatively slow — the per-class timeouts are in the 3–6 minute range. Only `WebConfigCorsTest`, `ConfigurationProviderServiceTest`, and the other pure unit tests are independent of Docker.

## Change-sensitive areas

| Area | Risk | Guarded by |
| --- | --- | --- |
| Request-ID generation | Any change to the hash or the ID format affects caching and result reuse; the controller tests assert the dedup behavior (cached start returns the ready result). | `HashGeneratorTest`, `FileConverterTest`, `AbstractTLRControllerTest` (cached-start assertions) |
| CORS policy for `/api/**` | Loosening or tightening the origin list, the origin-pattern matching, the method set, or the credentials flag changes the browser-facing contract; an empty `cors.allowed-origins` silently disables CORS. | `WebConfigCorsTest` (all six tests) |
| `/api/configuration` default map | A break in the `ConfigurationHelper` dependency or the service changes what clients see at `GET /api/configuration`. | `ConfigurationProviderServiceTest` |
| Tomcat `Accept-Language` locale cap | `server.tomcat.max-locale-count` / `TomcatConfig` has no dedicated test — configuration-only and currently unasserted. | — (none; runtime-only risk) |
| Temporary-file cleanup | `AbstractRunnerTLRService.runPipelineAsync` deletes all input files in a `finally` block; a failure there can leak files or break async cleanup. No test directly asserts the deletion, but the controller integration tests exercise the real pipeline path that creates and consumes the temp files, and `FileConverterTest` pins the conversion that creates them. | `FileConverterTest`, controller integration tests (indirectly) |
| Redis serialization | `RedisAccessor` stores plain strings; the read path (`AbstractService.getResultFromDatabase`) re-parses the stored `traceLinks`/`inconsistencies` shape. A mismatch changes how results are retrieved later. | `RedisAccessorTest`, `TraceLinkConverterTest`, controller integration tests (database-state assertions at each stage) |
| Response status selection | Start, wait, and timeout behavior is part of the public API contract; the status/message pairings are asserted exactly. | `testUtil.TestUtils`, `AbstractTLRControllerTest` (`testRetrievingResultForInvalidId`, `testHandleEmptyFile`, `test_runPipelineAndWaitForResult_helper`) |

## Source references

- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractTLRControllerTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArCoTLControllerTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCoForSadCodeControllerTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCoForSadSamCodeControllerTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCoForSadSamTLRControllerTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfigCorsTest.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfig.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/TomcatConfig.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ConfigurationProviderServiceTest.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ConfigurationProviderService.java`
- `src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ConfigurationProviderController.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/RedisConnectionTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/RedisRealConnectionTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/repository/RedisAccessorTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/util/FileConverterTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/util/HashGeneratorTest.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/util/TraceLinkConverterTest.java`
- `src/test/java/testUtil/TestUtils.java`
- `src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/ArchitectureTest.java`
- `.github/workflows/ci.yml`

## Related pages

- [Architecture](architecture.md) — the layering and request lifecycle the controller tests exercise; also where `WebConfig`, `TomcatConfig`, and the Spring wiring live.
- [Domains](domains.md) — the runner families and the naming drift between test classes and controllers.
- [Request IDs and result caching](concepts/request-ids-and-caching.md) — the dedup behavior the controller tests assert.
- [Response and error model](concepts/response-and-error-model.md) — the status/message pairings pinned by `TestUtils`.
- [Redis persistence integration](integrations/redis.md) — the persistence layer behind `RedisAccessorTest` and the controller tests.
- [ArDoCo runner integration](integrations/ardoco-runners.md) — why the controller tests double as the ArDoCo compatibility check.
- [Operations](operations.md) — the runtime configuration (`cors.allowed-origins`, Redis, Docker) the test suites depend on.
- [Workflow: pipeline execution](workflows/pipeline-execution.md) — the lifecycle the tests drive.
- [Workflow: result retrieval](workflows/result-retrieval.md) — the client-side retrieval experience the retrieval tests pin.
