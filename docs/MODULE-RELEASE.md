# Module release operations

[Agent release console](https://github.com/Tyr-Development/Tyr-Prefab/issues/8) (local issue 8, native issue ID 6732437048). This is the one canonical local operating procedure. Shared contract: [module dispatch](https://github.com/heatwaveqc/Tyr-Development-Standards/blob/4f703dae5f256dcbe6b8482744ef37dceed1c79f/docs/module-dispatch.md) and [module releases](https://github.com/heatwaveqc/Tyr-Development-Standards/blob/4f703dae5f256dcbe6b8482744ef37dceed1c79f/docs/module-releases.md).

The owner-authorized organization migration restored the release and dispatch workflows at the prior #142 pin, but routine release dispatch acceptance remains on hold following the hosted comment-provenance failure. The paired #148 caller update requires the separately owner-authorized exact Actions allowance update, settings mirror reconciliation, and fresh read-only rehearsal and `/tyr check` verification by the administrator. Source integration alone does not authorize release. The already published `0.1.0-dev` remains immutable; no version change is part of this adoption.

When the owner asks to prepare/stage a release, the responsible agent performs the engineering mechanics: resolve current main, committed `mod_version`, the newest exact-main push or trusted workflow-dispatch run (require success; never fall back from a newer failure) of `module-ci.yml`, standing distribution clearance and actual rights delta, release enablement, main-only `tyr-release`, immutable releases and unused version. Existing approved distribution scope carries forward; unresolved new rights require owner decision. Do not ask the owner to relay CI or click Actions when the console is available.

Post one authenticated owner-context comment to this console:

```text
/tyr stage <40-hex-main-SHA> <version> <main-CI-run-ID>
```

The documented bridge verifies the actual issue/owner/comment, exact source and CI, unique request receipt and downstream run; it can build a draft only, never publish. An explicit owner stage request is required; installing this infrastructure is not an unsolicited release request. `/tyr check <SHA> <version> <run-ID>` supplies read-only diagnosis when useful. Do not replay uncertain writes or rerun a stage job: reconcile the actual matching run, version and receipt first. Direct owner UI/gh dispatch is fallback, not the normal agent route.

Follow the exact downstream `Tyr release stage <SHA> <comment-ID>` run through completion. Independently verify the draft/tag/source/tree, JAR, `release-manifest.json`, `SHA256SUMS` and actual asset digests; give the owner the draft URL and single Publish action. Public publication remains manual. Verify the published immutable versioned artifact before any consumer dependency handoff. No automatic version bump or gameplay/pack build.

Module CI source/evidence pin `d2c0c3bf339dc53b7a30ef6e0a99a45ca74f795c`; organization-compatible release and bridge wrapper pin `4f703dae5f256dcbe6b8482744ef37dceed1c79f` (Standards #148; trusted inner tooling `6d8828f12ddf8a6c6af05b41732f5b539cacf8da`). Preserve native mod ID, Gradle version, exact product dependency locks and required contexts. The caller grants only job-local bridge actions/contents write and issues read; default token remains read-only. No PAT or cross-repository secret. Settings readbacks belong in [repository settings](repository-settings.md). Release source changes do not authorize runtime acceptance or destructive ref cleanup.
