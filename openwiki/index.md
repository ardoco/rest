---
okf_version: "0.3"
---

# Files

- [Architecture](architecture.md) - Layered controller, service, and repository design of the ArDoCo REST API, covering the AbstractController, AbstractService, and AbstractRunnerTLRService hierarchies, runner setup in controllers, application bootstrap with ApplicationConfig and WebConfig (model-format converter plus CORS for /api/**) and TomcatConfig (embedded-Tomcat connector locale cap), and the split between in-flight tracking and durable Redis storage.
- [Domains](domains.md) - The five trace-link recovery and inconsistency-detection domains of ArDoCo REST: endpoint paths, required multipart inputs, TraceLinkType prefixes, runner classes, the shared run-or-reuse execution machinery, and the payload shape each family returns.
- [Operations](operations.md) - How to build, run, deploy, and observe ArDoCo REST: Maven builds on the ardoco parent POM (2.3.0-SNAPSHOT) with the Spring Boot BOM and JUnit overrides, the README local run flow, runtime configuration and Spring profiles including the Tomcat Accept-Language locale cap, pattern-based CORS configuration, the docker-compose redis/redisinsight/app topology, the multi-stage Dockerfile (glibc Temurin runtime for ONNX Runtime, snapshot-prefix repository filter), and the GitHub Actions CI, docker-publish, and OpenWiki automations with Renovate-based dependency updates.
- [OpenWiki quickstart](quickstart.md) - Entry point for coding agents: one-paragraph system summary, task-routing map into the wiki hierarchy, and the key conventions (request-ID hashing, Redis persistence, async execution, CORS origin-pattern allowlist, ConfigurationHelper-backed /api/configuration, Tomcat Accept-Language locale cap), plus the generated-wiki maintenance note needed before touching code.
- [Testing](testing.md) - What the ArDoCo REST test suites cover and what to run after a change: the Testcontainers-based controller integration tests per runner family (AbstractTLRControllerTest plus subclasses), the six-test WebConfigCorsTest MockMvc CORS suite with subdomain-pattern and lookalike-origin tests, the ConfigurationProviderServiceTest unit test guarding /api/configuration, the RedisAccessor container tests, the utility unit tests, the ArchUnit ArchitectureTest rule, and the change-sensitive areas.

# Directories

- [concepts](concepts/)
- [integrations](integrations/)
- [workflows](workflows/)
