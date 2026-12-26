# Sphairas migration plan

**Status:** Initial planning direction agreed; detailed architecture,
acceptance gates, and implementation authorization remain open.
**Basis:** The migration draft supplied on 26 December 2026 and a preliminary
review of this repository. The original draft remains unchanged in the local,
git-ignored `notes` directory. This document is intended to be tracked in Git.

The stages, recommendations, and acceptance gates below are proposals. No
implementation, deadline, architecture decision, or removal of existing
functionality is authorized by this draft alone.

## 1. Goals and constraints

- Preserve the reliable grade, document, and report workflows and their data.
- Prepare for Kubernetes and remove the dependency on Payara Full; investigate
  Quarkus and Eclipse MicroProfile as the intended target technology.
- Replace OpenMQ with RabbitMQ without abruptly abandoning desktop clients.
- Move administration to the web, with appropriately scoped administrative
  roles, and eventually retire desktop-only administration.
- Aim for Schulconnex as the single source of class, course, and teacher data
  and moin.schule via Schulconnex as the single login option, subject to a
  school-by-school transition and confirmation of exceptional cases.
- Enable a future installation serving multiple schools without assuming that
  composed identifiers alone provide tenant isolation.
- Make the application maintainable by a new team through documentation,
  repeatable operations, tests, and an owned supply-chain process.
- Support the three current schools individually. January and June/July are
  constrained periods: each maintenance event or recovery should take no
  longer than 24 hours. Longer periods are acceptable at other times, subject
  to coordination with the affected schools. Confirm the exact measurement
  of these limits with each school.
- The project owner states that each school currently has exactly one authority
  and one provider, in a one-to-one relationship, and intends to retain that
  relationship. Confirm how it is enforced in existing data and future
  deployments.

## 2. Review of the original draft

### Strengths

- It starts with assessment, compatibility, and functional tests rather than
  treating the runtime change as a simple version upgrade.
- It recognizes the value of the existing data model and document API, and
  connects modernization with maintainability and administrator workflows.
- It accounts for the small number of current schools and their peak periods.
- It explicitly raises the multi-tenancy deployment question instead of
  assuming a shared service is automatically safe.

### Points to challenge or clarify

1. **Kubernetes does not require microservices.** Independently deployed
   services add network, deployment, observability, consistency, and support
   costs. Begin with clear module boundaries; split a service only when its
   operational or ownership benefit outweighs those costs. This
   service-by-service approach is now an agreed planning direction.
2. **Quarkus is not a drop-in Payara replacement.** Inventory and validate
   Faces/PrimeFaces, EJB behavior, transactions, timers, messaging, security,
   persistence, and packaging. Replacing an annotation alone does not preserve
   its lifecycle, locking, authorization, or transaction semantics. WAR
   splitting is not necessarily the right packaging model on the target.
3. **EclipseLink retention is an experiment, not yet a commitment.** Compare
   its integration and operational support on the chosen runtime with a
   provider migration. Test actual mappings, caches, queries, transactions, and
   schema behavior against representative data before deciding.
4. **RabbitMQ is more than a broker substitution.** Desktop subscriptions,
   transport and client-certificate authentication, topic semantics, ordering,
   delivery guarantees, reconnection, and the migration period require an
   explicit compatibility design. A bridge is an option, not a presumed
   solution; test it if selected.
5. **Multi-tenant identifiers do not prove isolation.** Tenant selection,
   authorization, database queries and constraints, files, caches, messaging,
   scheduled jobs, backups, logs, and support access all need an isolation
   model and adversarial tests. One-school-per-pod and a shared database are
   separate decisions; separate pods alone do not isolate shared data.
6. **Single-provider identity and imports create transition dependencies.**
   Confirm every school's readiness, account mapping, administrative and
   emergency access, provider outages, import reconciliation, and what happens
   to existing non-Schulconnex data before removing old methods.
7. **Delete legacy code only after proving it is unused.** Inventory deployed
   and school-specific behavior first; preserve contract tests and a
   deprecation path. Documentation and supply-chain work should start early
   and continue throughout the migration rather than wait for a later phase.

## 3. Current baseline and investigation limits

This is a preliminary source review, not a complete assessment. It was made on
`addOAuth2` at commit `5aa4a87`, whereas this planning branch starts from
`dev`. Verify branch-specific behavior against the intended deployment before
using it as a migration baseline:

- The current deployment documents separate `/web` and `/service` WARs on
  Payara; calendar functionality is packaged in the service WAR. Existing
  clients may have explicit URL overrides and require migration.
  See [deployment configuration](deployment-configuration.md).
- The root [Maven build](../pom.xml) lists persistence, calendar, web, shared
  server libraries, and service modules. The web module currently uses
  Faces/PrimeFaces, FOP, and Payara-specific dependencies; the service packages
  persistence and calendar modules. See the [web build](../server-web/pom.xml)
  and [service build](../server-service/pom.xml).
- Source examples include EJB timers, locks, transactional annotations, and
  message-driven consumers. These are behavior to inventory, not merely
  imports to remove. A small number of existing unit-test files were found;
  neither their coverage nor production behavior has been assessed.
- The web and service use different authentication mechanisms, and the
  documented internal calls depend on mutual TLS. Existing certificate-based
  desktop and messaging access must be included in the compatibility inventory.
- The `addOAuth2` branch implements OAuth2 login for the intended Schulconnex
  integration; the project owner reports it is working. This work is not
  included in the `dev` baseline of this planning branch and has not been
  independently verified as part of this plan. Keep it as an input to future
  migration and compatibility testing, not as evidence that the production
  schools have adopted it. Its integration into `dev` or production requires
  a separate decision and release.
- A prior desktop messaging investigation resolved one client certificate
  selection issue, but connection establishment alone does not prove event
  delivery. Re-establish the present baseline before choosing a replacement.

The older local EJB-to-REST notes are useful historical input, but their status
and task list need verification against current code; they must not be treated
as an authoritative remaining-work list.

## 4. Planning directions and decisions

The following initial directions were agreed with the project owner on
26 December 2026. They guide further planning; they are not final architecture
or implementation approvals.

| ID | Decision | Current direction and remaining decision |
| --- | --- | --- |
| D1 | Deployment and tenant isolation | **Agreed direction:** compare per-school, shared, and hybrid deployments; isolated school deployments are acceptable for an intermediate production milestone. Select long-term isolation boundaries from security, operational, and cost evidence. |
| D2 | Runtime and UI | **Agreed direction:** target Quarkus and prefer retaining Faces/PrimeFaces, but consider alternatives if necessary. Validate the integration and keep a fallback; the fallback and acceptance criteria remain open. |
| D3 | Persistence | **Open:** compare EclipseLink with alternatives using representative experiments before deciding whether to retain or replace it. |
| D4 | Desktop and messaging transition | **Agreed direction:** support desktop administration until agreed web parity; inventory message-delivery needs and compare a bridge with client upgrades. Client versions, delivery guarantees, and cutover remain open. |
| D5 | Identity and Schulconnex | **Agreed direction:** transition each school when ready, keeping agreed fallback access. Define readiness, fallback, and retirement criteria. |
| D6 | Delivery constraints | **Agreed direction:** no fixed timeline, a small team with negotiable capacity, and three pilot schools migrating sequentially. A preferred first pilot exists but is not identified in this document. Each maintenance event or recovery is limited to 24 hours in January and June/July; precise measurement, other windows, and data-loss limits remain open. |
| D7 | Service boundaries | **Agreed direction:** split into independently deployed services only when a clear benefit justifies the cost; no printing or configuration split is predetermined. |

The first assessment priority is the workflow inventory and behavioral/testing
baseline in Stage 1. Focused feasibility experiments can follow once their
baseline prerequisites are available.

Record each final decision, alternatives, evidence, owner, and date here or in a
linked decision record. Unresolved decisions block only the dependent work,
not independent assessment, tests, or documentation.

## 5. Proposed stages

Stages overlap where their prerequisites permit. Each gate is a proposed
approval checkpoint; detailed thresholds and sign-off owners must be agreed.

### Stage 0: Agree scope and operating constraints

**Work**
- Refine D1-D7 with school stakeholders; confirm maintenance ownership,
  budget/capacity, deployment environments, and permitted maintenance windows.
- Map which schools use which server/client versions, login methods, imports,
  integrations, configuration, and custom report templates. Verify the
  stated one-to-one school, authority, and provider relationship in existing
  data and document how to enforce it.
- Record differences between the deployed baseline, `dev`, and `addOAuth2`,
  including authentication. Include the existing OAuth2 implementation in
  future tests and planning without assuming it has already been released.
- Agree recovery objectives, support expectations, and what constitutes a
  compatible desktop release and a successful school migration.

**Gate:** Stakeholders approve the scope, decision owners, pilot-selection
criteria, initial acceptance criteria, and a way to resolve open questions.

### Stage 1: Establish a protected baseline

**Work**
- Document deployment topology, external and internal APIs, authorization,
  desktop and browser workflows, messaging, persistence, scheduled jobs,
  configuration, report generation, and operational dependencies.
- Establish repeatable builds and a representative test environment. Capture
  sanitized or synthetic fixtures; do not copy school data without an approved
  privacy and access process.
- Add characterization and contract tests for login, imports, administrative
  operations, grade submission and repeat submission, document retrieval,
  event delivery/reconnection, and generated reports. Record relevant
  performance and failure-recovery behavior.
- Inventory schema generation and existing data issues. Prove a coordinated
  backup and restore of database, configuration, certificates/secrets, and
  report resources in a non-production environment.
- Produce an SBOM and dependency/license inventory, document scan ownership
  and remediation cadence, and prioritize risks without waiting for a later
  migration stage.

**Gate:** The agreed critical workflows have repeatable baseline evidence,
restore has been demonstrated, and known gaps and risks have owners. No
unused-code deletion is approved solely because a static search found no use.

### Stage 2: Validate architecture and choose boundaries

**Prerequisite:** Stage 1 baseline for each workflow used in a spike.

**Work**
- Prototype the target runtime with a representative end-to-end slice: UI,
  service, transaction, persistence, security, and a generated report.
  Evaluate Faces/PrimeFaces, FOP and report fidelity, JAXB compatibility,
  desktop dependencies, and Payara-specific integrations.
- Compare persistence options against real mappings, concurrency, cache
  behavior, schema migration, and existing data. Evaluate support and
  operational ownership, not only whether the application starts.
- Map each EJB feature to its required semantics, including timers,
  asynchronous execution, locks, security, rollback, and transaction
  boundaries. Design explicit equivalents and tests.
- Compare deployment options: isolated per-school stacks or workloads,
  shared workloads, and hybrid approaches; separately compare database,
  storage, broker, and secret isolation. Model the realistic 50-100-school
  scenario and test the stated 1,000-2,000-school ambition as a capacity
  hypothesis, not a promise.
- Define trusted tenant resolution and isolation across every boundary,
  including background and cross-tenant administrative operations.

**Gate:** Documented, reproducible spike results; decisions D1-D3 and D7,
including chosen trade-offs and fallback paths, are approved before dependent
runtime or tenant implementation begins.

### Stage 3: Prepare compatibility and operational foundations

**Prerequisites:** Stage 1; each change also requires the relevant Stage 2
decision.

**Work**
- Isolate server-specific capabilities behind clear boundaries and preserve
  externally observable contracts. Make small, independently verifiable
  changes on the existing runtime where feasible.
- Version APIs and events where necessary; document desktop compatibility,
  client-certificate behavior, configuration migration, and deprecations.
- Design versioned, reversible database and configuration migrations; test
  rollback and explicitly identify changes that cannot safely be reversed
  after new writes.
- Prepare container and Kubernetes operation: health/readiness, shutdown,
  secrets, configuration, persistent resources, monitoring, logs, backups,
  restore, scaling, and runbooks. Do not equate container startup with
  application readiness.
- Inventory server dependencies shared with the desktop, including NetBeans
  libraries. Move shared code only after choosing ownership, versioning, and a
  compatible release process.

**Gate:** Contract and operational tests pass for each changed boundary;
deployment and recovery procedures have been rehearsed without production
data loss.

### Stage 4: Migrate runtime and messaging incrementally

**Prerequisites:** Approved runtime, persistence, and messaging decisions;
baseline and rollback/recovery plans.

**Work**
- Migrate one vertical workflow at a time, retaining equivalent authorization,
  transactions, persistence behavior, and observable results. Decide whether
  coexistence with Payara is needed for remaining workflows.
- Design and implement the selected OpenMQ-to-RabbitMQ transition, including
  desktop compatibility and certificate/authentication changes. Specify
  publishers, consumers, routing, ordering and duplication expectations,
  outages, reconnects, and monitoring. If bridging or dual publishing is
  chosen, explicitly address duplicate and lost events and cutover ownership.
- Verify database migration and report output with representative datasets;
  compare functional results and agreed performance against the baseline.

**Gate:** The agreed workflows and desktop event scenarios pass end-to-end on
the candidate runtime, failures are recoverable as agreed, and a rehearsed
cutover and rollback plan is approved.

### Stage 5: Web administration and external integrations

**Prerequisites:** Stage 1 inventory; agreed authorization and transition
decisions. Individual features may begin earlier if their dependencies permit.

**Work**
- Define administrative permissions and audit requirements, including
  authorization across classes, courses, and tenant boundaries.
- Deliver administration and configuration in prioritized vertical slices;
  compare each slice with the corresponding desktop workflow.
- Add Schulconnex import controls, visibility, reconciliation, error handling,
  and recovery. Confirm behavior for data that the source cannot supply.
- Plan identity/account mapping and a school-by-school moin.schule transition,
  including accessibility, support, recovery, and provider outage procedures.

**Gate:** Administrators and school representatives accept workflow parity
and access controls; imports and login meet the agreed recovery and support
criteria. Desktop and legacy authentication remain supported until their
individual retirement gates are met.

### Stage 6: Pilot, expand, and retire legacy components

**Prerequisites:** Applicable Stage 4 and 5 gates, and explicit pilot-school
agreement.

**Work**
- Rehearse migration and restore using representative data, then migrate the
  three pilot schools sequentially during approved windows. Their order remains
  to be agreed. Verify records, reports, access, events, performance, and
  support procedures with school representatives.
- Monitor against agreed success and rollback thresholds; correct findings
  before progressing to the next agreed rollout step.
- Retire desktop-only administration, legacy login/import paths, Payara,
  OpenMQ, and unused code only when their dependencies are gone, support
  windows have expired, and each affected school has accepted the change.

**Gate:** Each school signs off; recovery evidence, operational ownership,
documentation, and support handover are complete. Retirement decisions are
recorded separately for each legacy component.

## 6. Cross-cutting acceptance and risk management

- **Privacy and isolation:** define data classification and retention; test
  that one school cannot access another school's records, files, messages,
  caches, jobs, or backups. Include administrative and failure paths.
- **Behavioral fidelity:** compare grades, documents, report contents,
  permissions, and notifications with the baseline. Agree acceptable
  differences before release.
- **Resilience:** test restart, broker and identity-provider outages, failed
  imports, backup restore, and any migration rollback or forward-recovery
  path. Define numerical recovery and outage objectives with stakeholders.
- **Performance:** measure representative term-report workloads, including
  concurrent schools and users. Set throughput, latency, and resource limits
  from observed baselines and agreed service levels, not assumptions.
- **Supply chain:** maintain an SBOM, license inventory, vulnerability
  triage and remediation ownership, supported dependency versions, and a
  documented exception process.
- **Handover:** maintain architecture and data-flow diagrams, developer setup,
  support and deployment runbooks, decision records, and onboarding material.

## 7. Immediate next discussion

1. How is the 24-hour limit for each maintenance event or recovery in January
   and June/July measured, and what are the acceptable data-loss and support
   limits for each school? Confirm the pilot order with the schools.
2. Which school-specific workflows, client versions, identities, imports, and
   message-delivery guarantees must remain supported during the transition?
3. How is the one-to-one school, authority, and provider relationship enforced
   in current data and in the future product?
4. Who will make architecture and school acceptance decisions, and how much
   time can the small team devote to migration alongside maintenance?
5. What evidence would make the Quarkus/UI and persistence experiments
   acceptable, and what fallback should be used if they fail?

After these answers, revise the decision table, identify the first approved
work packages and their owners, and agree measurable gate criteria. Do not
start implementation until the relevant scope and decisions are accepted.
