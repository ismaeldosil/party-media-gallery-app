# Update log

## 2026-12-02
* **Creation**: [PGAPP-0013](tickets/PGAPP-0013-gradle-parallel-tooling.md): the parallel IDE sync property stays in `gradle.properties`.

## 2026-12-01
* **Update**: [product overview](product/overview.md), [design system](design/design-system.md) and [manual testing](runbooks/manual-testing.md) say Android runs the shared app; [PGAPP-0012](tickets/PGAPP-0012-android-shared-app-root.md) records the change.
* **Creation**: [Reading guide](READING-GUIDE.md), [How we write documentation here](WRITING-STYLE.md), the generated `index.md` files and `scripts/okf-bundle.py` (PGAPP-0010): `docs/` becomes an OKF v0.2 bundle.
* **Creation**: [product overview](product/overview.md), [roadmap](plans/roadmap.md), [brand identity](design/brand-identity.md), [design system](design/design-system.md), [GitFlow](guides/gitflow.md), [testing strategy](guides/testing-strategy.md), [data layer](architecture/data-layer.md), [manual testing](runbooks/manual-testing.md) (PGAPP-0010): migrated from the old documentation repository and checked against the code; what the code contradicts is listed in each document.
* **Deprecation**: `docs/reference/` and the Compose iOS ticket list are removed (PGAPP-0010). The first described a Ktor and Firestore backend that does not exist; the second is done (`MainViewController` in iOS). Both stay in git history.
* **Update**: the ticket records move to [tickets](tickets/) and the integration plan to [plans](plans/PGAPP-0005-server-integration-plan.md), with OKF frontmatter; the plan's authentication row now says sign-in is a mock on every platform (PGAPP-0010).

## 2026-11-30
* **Creation**: [PGAPP-0005](plans/PGAPP-0005-server-integration-plan.md) to [PGAPP-0009](tickets/PGAPP-0009-documentation-matches-repository.md): server integration plan, build repairs and documentation fixes.
