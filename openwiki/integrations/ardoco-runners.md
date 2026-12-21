---
type: Integration
title: ArDoCo runner integration
description: How the REST layer binds to the external ArDoCo libraries (pipeline-id, pipeline-tlr, text-preprocessing) — the runner classes Ardocode, Arcotl, Swattr, Transarc and InconsistencyDetection, their setUp signatures and configuration objects, ModelFormat conversion and the WebConfig MVC wiring (converter registration plus pattern-based CORS for /api/**), throwaway temp output directories, additionalConfigs handling, and the /api/configuration endpoint backed by ArDoCo's ConfigurationHelper.
tags: [ardoco-runners, integration, pipeline-tlr, pipeline-id, text-preprocessing, configuration, model-format, cors, webconfig]
verified:
  - by: openwiki/0.9.0
    at: 2026-11-30T18:34:04.256Z
sources:
  - id: openwiki-source-aed92bcc8ea721affa9f52be
    resource: repo://architecture_decisions.md
  - id: openwiki-source-2355f81d7cf522f8dbdaabd4
    resource: repo://pom.xml
  - id: openwiki-source-17e67da21bbb452f6e1b70e3
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/api_response/TraceLinkType.java
  - id: openwiki-source-a420f4179889786e59957253
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/AbstractController.java
  - id: openwiki-source-3fd9f130687bd87d75f9c8c3
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArCoTLController.java
  - id: openwiki-source-973f8fea30d6b321ca0bc401
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ArDoCodeController.java
  - id: openwiki-source-8b2a97197949b86658884bf4
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/ConfigurationProviderController.java
  - id: openwiki-source-c909e387f9efb6c793afd176
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/InconsistencyController.java
  - id: openwiki-source-cad26ad9528b11695a3827dd
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/SwattrController.java
  - id: openwiki-source-0acda492e39a2ad0bb187742
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/controller/TransArCController.java
  - id: openwiki-source-f5df1fa4999bf0efe9f01e6b
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/FileConverter.java
  - id: openwiki-source-98e8b8003b4c402c08f37fcd
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/converter/ModelFormatTypeConverter.java
  - id: openwiki-source-5234cb96d26784ace8285f29
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/exception/GlobalExceptionHandler.java
  - id: openwiki-source-fbe8e79a4110d3bef05db863
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/AbstractRunnerTLRService.java
  - id: openwiki-source-c7cab41393f5428b55d377f6
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ConfigurationProviderService.java
  - id: openwiki-source-bd27e22b24a569b1300c8892
    resource: repo://src/main/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfig.java
  - id: openwiki-source-c8948fffa3abb80f9c097fd5
    resource: repo://src/main/resources/application-local.properties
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
  - id: openwiki-source-55bf7b5d71af758acd5cf9f7
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/api/service/ConfigurationProviderServiceTest.java
  - id: openwiki-source-38d559d093403a874d5a302e
    resource: repo://src/test/java/edu/kit/kastel/mcse/ardoco/tlr/rest/WebConfigCorsTest.java
generated: { by: "openwiki/0.9.0", at: "2026-11-30T18:34:04.256Z" }
---

# ArDoCo runner integration

ArDoCo REST does not implement trace-link recovery itself. It is a thin HTTP layer around the external ArDoCo libraries: the REST layer only shapes the request (multipart handling, request-ID generation, runner setup) and then delegates the actual analysis to a runner class from the ArDoCo project. This page documents how the REST layer binds to those libraries — which runner classes exist, how each runner's `setUp` signature maps to the endpoint's multipart inputs, how the `inputArchitectureModelFormat` parameter is converted to ArDoCo's `ModelFormat`, why the runner's output directory is a throwaway temp directory, and how `/api/configuration` exposes ArDoCo's default configuration keys for clients to reuse as `additionalConfigs`.

## The ArDoCo libraries as Maven dependencies

The REST layer pulls in the external ArDoCo libraries as Maven dependencies (`pom.xml`):

| Artifact | Purpose |
| --- | --- |
| `io.github.ardoco.core:common` | Core ArDoCo types used by the REST layer (`ArdocoRunner`, `ArdocoResult`, `ModelFormat`, configuration utilities) |
| `io.github.ardoco.id:pipeline-id` | The inconsistency-detection pipeline (the `InconsistencyDetection` runner) |
| `io.github.ardoco.tlr:pipeline-tlr` | The trace-link recovery pipelines (the `Ardocode`, `Arcotl`, `Swattr`, `Transarc` runners) |
| `io.github.ardoco.tlr:text-preprocessing` | Text preprocessing support used by the TLR pipelines |

All four are resolved at the ArDoCo snapshot version `${ardoco.version}`. The REST artifact itself (`io.github.ardoco:rest`, `2.1.0-SNAPSHOT`) does not define that property: it is a child of the ArDoCo parent POM `io.github.ardoco:parent:2.3.0-SNAPSHOT` and inherits `ardoco.version` from it, so the REST layer tracks the ArDoCo codebase it sits on top of, one snapshot bump at a time.

`${ardoco.version}` resolves through three repositories declared in `pom.xml`:

| Repository id | URL | Used for |
| --- | --- | --- |
| `mavenCentral` | `https://repo1.maven.org/maven2/` | releases |
| `mavenSnapshot` | `https://central.sonatype.com/repository/maven-snapshots/` | snapshots only |
| `ardocoSnapshots` | `https://gitlab.kit.edu/api/v4/groups/253644/-/packages/maven` | snapshots only |

The `ardocoSnapshots` repository is the newest of the three: a public, read-only Maven package mirror group of the ArDoCo project on `gitlab.kit.edu`, so the snapshot builds carrying the current runner APIs resolve even when they are not yet available on the Sonatype snapshots repository.

This is the boundary in the other direction too: the REST layer does not import any ArDoCo *stage* implementations — every analysis happens inside `runner.run()` on the external libraries.

## Runner classes and their setup signatures

Each runner family has a dedicated controller that instantiates and configures the external ArDoCo runner class itself, in the controller layer (a documented trade-off — see [Architecture](../architecture.md)). The runner classes come from `edu.kit.kastel.mcse.ardoco.tlr.execution` (TLR runners) and `edu.kit.kastel.mcse.ardoco.id.execution.runner` (inconsistency detection), all extending `ArdocoRunner`:

| Controller | Base path | Runner class | `setUp` signature (in order) |
| --- | --- | --- | --- |
| `ArDoCodeController` | `/api/ardocode` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Ardocode` | text file, `CodeConfiguration`, configs, output dir |
| `ArCoTLController` | `/api/arcotl` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Arcotl` | `ArchitectureConfiguration`, `CodeConfiguration`, configs, output dir |
| `SwattrController` | `/api/swattr` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Swattr` | text file, `ArchitectureConfiguration`, configs, output dir |
| `TransArCController` | `/api/transarc` | `edu.kit.kastel.mcse.ardoco.tlr.execution.Transarc` | text file, `ArchitectureConfiguration`, `CodeConfiguration`, configs, output dir |
| `InconsistencyController` | `/api/find-inconsistencies` | `edu.kit.kastel.mcse.ardoco.id.execution.runner.InconsistencyDetection` | text file, architecture file, `ModelFormat`, configs, output dir |

Two observations follow from these signatures:

1. **The TLR runners take `ArchitectureConfiguration`/`CodeConfiguration` objects; the ID runner does not.** `InconsistencyDetection.setUp` takes the text and architecture files directly plus the `ModelFormat` — no configuration objects — because the ID pipeline only needs the architecture model, not a separate code model.
2. **The TLR runners always use `CodeConfiguration.CodeConfigurationType.ACM_FILE`.** Every runner that accepts code takes the uploaded `.acm` file as `new CodeConfiguration(inputFileMap.get(CODE_PARAMETER), CodeConfiguration.CodeConfigurationType.ACM_FILE)`. The REST layer has no other code-input mode; a different code source would require a new `CodeConfigurationType` and a new endpoint parameter.

The `ArchitectureConfiguration` constructor takes the architecture-model file and the `ModelFormat` enum value — which is where the `inputArchitectureModelFormat` request parameter ends up (see [ModelFormat conversion](#modelformat-conversion)).

```mermaid
flowchart TD
    REQ["POST start or start-and-wait with multipart form"] --> CONV["Controller converts uploads to temp files in java.io.tmpdir"]
    CONV --> CFG["parseAdditionalConfigs reads the optional JSON into a sorted map"]
    CFG --> ID["generateRequestId builds keyPrefix:projectName + hash"]
    ID --> SETUP["Controller constructs ArchitectureConfiguration and CodeConfiguration"]
    SETUP --> NEW["Instantiate the runner class: Ardocode, Arcotl, Swattr, Transarc or InconsistencyDetection"]
    NEW --> UP["runner.setUp inputs, configuration objects, configs, temp output dir"]
    UP --> SVC["AbstractRunnerTLRService.runPipeline checks both stores"]
    SVC -->|new| ASYNC["runPipelineAsync calls runner.run on the external ArDoCo libraries"]
    ASYNC --> RES["ArdocoResult converted to raw JSON and stored in Redis"]
```

*How a request is bound to the external ArDoCo runner, from multipart input to the asynchronous `runner.run()` call.*

## ModelFormat conversion

The `inputArchitectureModelFormat` request parameter is bound to the `ModelFormat` enum from `edu.kit.kastel.mcse.ardoco.core.api.models`, which is part of the external ArDoCo libraries. This is done by `ModelFormatTypeConverter`:

```java
@Component
public class ModelFormatTypeConverter implements Converter<String, ModelFormat> {
    @Override
    public ModelFormat convert(String source) {
        try {
            return ModelFormat.valueOf(source);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid architecture model type: " + source, e);
        }
    }
}
```

`WebConfig` — the Spring MVC wiring class (`WebMvcConfigurer`) of the REST layer — does two jobs. In `addFormatters` it registers `ModelFormatTypeConverter` as a Spring MVC converter, so the `inputArchitectureModelFormat` request parameter binds directly to the `ModelFormat` enum value. In `addCorsMappings` it applies the CORS policy for the API: the `cors.allowed-origins` property is read as a list (entries trimmed, empty entries dropped) and registered via `allowedOriginPatterns` for the `/api/**` mapping with only the `GET` and `POST` methods allowed and credentials not allowed. Because the entries are origin *patterns*, wildcard entries such as `https://*.ardoco.de` are supported and match any subdomain, while lookalikes such as `https://ardoco.de.evil.example` or `https://evilardoco.de` do not match. An empty property value disables CORS entirely, i.e. no CORS headers are emitted at all. The shipped `application.properties` defaults to `cors.allowed-origins=https://ardoco.de,https://*.ardoco.de` (overridable, e.g. via the `CORS_ALLOWED_ORIGINS` environment variable), and the `local` profile extends the list with `http://localhost:3000` and `http://localhost:8000` for a locally served web frontend.

An unknown format name surfaces as `IllegalArgumentException("Invalid architecture model type: ...")`, which the `GlobalExceptionHandler` maps to a 422 error body. The set of valid values is defined by the ArDoCo libraries themselves — the REST layer does not maintain its own list, so a new ArDoCo model format becomes available automatically without a REST-layer change. The whole MVC wiring — the converter import and the CORS preflight behavior — is pinned by `WebConfigCorsTest`: the test imports `WebConfig` together with `ModelFormatTypeConverter` and a dummy `/api/ardocode` controller into a minimal MockMvc context (without Redis or an ArDoCo pipeline) and asserts that a preflight from an allowed origin is answered with the echoed `Access-Control-Allow-Origin` plus `Access-Control-Allow-Methods: GET,POST` and no `Access-Control-Allow-Credentials` header, that a foreign origin, a lookalike of the subdomain pattern, and a non-allowed method (`DELETE`) are rejected with 403, that a request from `https://tv.ardoco.de` matches the `https://*.ardoco.de` pattern on both the preflight and an actual POST, and that with `cors.allowed-origins` empty no CORS headers are emitted.

The REST layer does not perform any file-type validation beyond the empty-file check in `FileConverter`. Whether the uploaded file is actually a model of the requested format is checked by ArDoCo itself when the runner runs the pipeline. This is a documented decision ("So far no file checks have been implemented. This is left to ArDoCo itself"), so the REST layer only rejects empty files (422) and lets ArDoCo surface format errors as pipeline failures (500).

## Throwaway temp output directories

Every runner's `setUp` call includes a `File` argument that is the runner's **output directory**. The REST layer never exposes this directory — it is a throwaway temp directory created per request:

```java
Files.createTempDirectory("ardoco-sad-code").toFile()
```

The prefix differs per family: `ardoco-sad-code` (ArDoCode), `ardoco-sam-code` (ArCoTL), `ardoco-sad-sam` (SWATTR), `ardoco-sad-sam-code` (TransArC), `ardoco-id` (InconsistencyDetection). The temp directory exists only because the ArDoCo runners require an output directory — the REST layer never reads from it, because results are returned via the API rather than as output files. This is a documented design decision ("The output directory, which is required by ardoco when running any pipeline, is internally set to a temporary directory and is not made available to the outside, since the result will be returned in form of a response entity").

The input files are also temporary: `FileConverter.convertMultipartFileToFile` writes each uploaded multipart file to `System.getProperty("java.io.tmpdir")`, and the `finally` block in `AbstractRunnerTLRService.runPipelineAsync` deletes all of them after the pipeline finishes (or fails). The temp output directory itself is never deleted by application code — the `finally` block deletes only the converted input files — since it never contains anything the client needs.

## Passing additionalConfigs to the runner

The optional `additionalConfigs` request parameter is a JSON string that `AbstractController.parseAdditionalConfigs` parses with the Spring-managed Jackson 3 `JsonMapper` bean (`jsonMapper.readValue(additionalConfigsJson, new TypeReference<Map<String, String>>() {})`) into a `TreeMap<String, String>`. A `null` or blank parameter yields an empty map, and any parse failure raises `tools.jackson.core.JacksonException`, which the method rethrows as `FileConversionException("Invalid JSON format in 'additionalConfigs' parameter")` — a 422 via the `GlobalExceptionHandler`. Each of the five controllers then wraps the map with `SortedMaps.immutable.withSortedMap(...)` into an `ImmutableSortedMap<String, String>` and passes it directly to the runner's `setUp` — the ArDoCo libraries themselves interpret the configuration keys, so the REST layer has no schema for them. The config keys and values a client can use are exactly what `/api/configuration` returns (see [The /api/configuration endpoint](#the-apiconfiguration-endpoint)); a client can fetch that map and feed any subset of it back as `additionalConfigs`.

Note that `additionalConfigs` is deliberately not part of the request-ID hash — two requests that differ only in configuration collide on the same ID and reuse the cached result (see [Request IDs and result caching](../concepts/request-ids-and-caching.md)).

## The /api/configuration endpoint

`ConfigurationProviderController` exposes `GET /api/configuration`, which returns ArDoCo's default configuration as a `Map<String, String>` of config keys and their default values. The REST layer itself performs no discovery work at all: `ConfigurationProviderService.getDefaultConfiguration()` is a single delegation to the ArDoCo core library —

```java
public Map<String, String> getDefaultConfiguration() {
    return ConfigurationHelper.getDefaultConfigurationOptions().castToSortedMap();
}
```

`ConfigurationHelper` comes from the `io.github.ardoco.core:common` dependency, and it is where the reflection-based discovery lives: it finds the `AbstractConfigurable` classes of the ArDoCo codebase, instantiates them, and collects every `@Configurable` field's key and default value, which `castToSortedMap()` returns as a sorted map. There is no REST-layer Reflections scan, no per-request instantiation of configurables in REST code, and no REST-layer field conversion — the reflection machinery, and everything it implies (which configurable classes exist, how their fields are keyed and stringified), lives entirely inside the ArDoCo dependency. The practical consequence is that the endpoint automatically tracks new ArDoCo versions: any configurable class the library adds shows up in the response without a REST-layer change, and the REST layer needs no update when the discovery internals change.

The endpoint is a *discovery* mechanism: the returned map is exactly the set of `additionalConfigs` keys the ArDoCo libraries accept, so a client can fetch it and feed any subset of it back as `additionalConfigs` on a pipeline-start request (see [Passing additionalConfigs to the runner](#passing-additionalconfigs-to-the-runner)).

`ConfigurationProviderServiceTest` pins the service end-to-end against the real dependency: it instantiates `ConfigurationProviderService` directly (no Spring context, no Redis), asserts that `getDefaultConfiguration()` does not throw and that the returned map is not empty, and prints every entry as `key = value` — so the test output doubles as a human-readable list of the current ArDoCo defaults.

One deviation from the shared request scheme: `InconsistencyController` overrides `generateRequestId` and builds its IDs as `SAD_SAM` key prefix + `"Inconsistency:"` + projectName + hash — for example `swattrResultInconsistency:bigbluebutton<hash>`, since `TraceLinkType.SAD_SAM`'s key prefix is `swattrResult`. This keeps inconsistency runs in their own request-ID/cache namespace and prevents collisions with SWATTR runs (`swattrResult:projectName<hash>`), even though both controllers share `TraceLinkType.SAD_SAM`.

The result-conversion side of the integration — how the `ArdocoResult` produced by `runner.run()` is turned into the per-family JSON payload — is covered in [Architecture](../architecture.md) and [Response and error model](../concepts/response-and-error-model.md). In brief: each runner family has its own concrete `AbstractRunnerTLRService` subclass whose `convertResultToJsonString` converts the runner-specific trace links (and, for inconsistency detection, also the inconsistencies) via `TraceLinkConverter`/`InconsistencyConverter`, then stores the raw JSON in Redis under the request ID.

## Testing

The runner integration is pinned by integration tests that run against a live Redis container (`redis:7.0-alpine` via Testcontainers):

- `AbstractTLRControllerTest` and its four subclasses — `ArCoTLControllerTest`, `ArDoCoForSadCodeControllerTest`, `ArDoCoForSadSamCodeControllerTest`, and `ArDoCoForSadSamTLRControllerTest` — exercise the full start → poll → retrieve flow for the four TLR endpoints, including the `start-and-wait` variants and the empty-file rejection path. The tests use real project artifacts (`bigBlueButton/bigbluebutton.txt`, `codeModel.acm`, `bbb.repository` for PCM, `bbb.uml` for UML) — so they exercise the actual `ModelFormat` binding and the actual ArDoCo runner setup, not mocked runners.
- `ArDoCoForSadSamCodeControllerTest` and `ArDoCoForSadSamTLRControllerTest` both run against `ModelFormat.UML` *and* `ModelFormat.PCM`, pinning the `ArchitectureConfiguration` + `ModelFormat` binding from both formats.
- `ArDoCoForSadCodeControllerTest` covers the sad-code runner, whose `setUp` only takes text + code (no `ArchitectureConfiguration`).
- The inconsistency endpoint (`/api/find-inconsistencies`) has no controller test — of the five runner endpoints, only the four TLR families are pinned this way.
- `HashGeneratorTest`, `FileConverterTest`, and `TraceLinkConverterTest` pin the file-to-hash, multipart-to-file, and trace-link-to-JSON conversions that sit between the HTTP layer and the runner.
- `ConfigurationProviderServiceTest` pins the `ConfigurationHelper`-backed discovery of `/api/configuration` — non-empty defaults, no exceptions — against the real ArDoCo dependency.
- `WebConfigCorsTest` pins the MVC wiring itself — the `ModelFormatTypeConverter` import and the CORS preflight behavior of `WebConfig` — in a minimal MockMvc context, without Redis or an ArDoCo pipeline.

Because the controllers call the external runners' `setUp` directly and the integration tests run the real ArDoCo pipelines, the tests double as the compatibility check for the snapshot libraries: an ArDoCo snapshot that changes a runner's `setUp` signature fails the build in the controllers, while a behavioral change in a runner or converter breaks the controller tests.

## Related pages

- [Architecture](../architecture.md) — the controller/service/repository layering and the request lifecycle that wraps the runner setup.
- [Domains](../domains.md) — the five runner families and their endpoint paths, trace-link types, and required multipart inputs.
- [Request IDs and result caching](../concepts/request-ids-and-caching.md) — how the request ID is built and why `additionalConfigs` is not hashed.
- [Response and error model](../concepts/response-and-error-model.md) — the success envelope and the per-family payload shapes the runners produce.
- [Workflow: pipeline execution](../workflows/pipeline-execution.md) — the end-to-end start → poll → retrieve flow.
- [Testing](../testing.md) — the test tree, including the controller integration tests.
- [Redis persistence integration](redis.md) — how the runner results are persisted.
