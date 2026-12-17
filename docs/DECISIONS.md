# Loadout Manager — Decision log

Checkpoint: 2026-12-17. All entries below are accepted unless marked otherwise. IDs are assigned retrospectively for traceability, not original decision dates. Current specification: [DESIGN.md](DESIGN.md). Implementation checkpoint: [DEVELOPMENT.md](DEVELOPMENT.md).

## ADR-001 — Backend owns domain behaviour
Context: avoid duplicated business logic and inconsistent projections.
Decision: React submits intent and renders DTOs; backend validates, decides, mutates, calculates and filters.
Consequences: UI does not reconstruct domain state or enforce business rules independently. Presentation/input state is permitted.

## ADR-002 — Canonical packed quantities
Context: repeated item references and physical inventory tracking add complexity.
Decision: one PackedItem per GearItem ID per Loadout, with planned quantity; create immediately, remove at zero. Packed View is the reconciliation reference.
Consequences: no live consumption or physical instance tracking. Uncounted BB representation remains open.

## ADR-003 — Slot compatibility as a set
Context: a single classification cannot express multipurpose equipment.
Decision: retain Set<SlotType>; empty means packed-only; null invalid. Remove storageOnly. MISC is the generic fallback.
Consequences: no redundant flag or inheritance for classification. Compatibility is distinct from assignment.

## ADR-004 — Qualitative assignment
Context: independent equipped quantities would introduce allocation and synchronization logic without a current requirement.
Decision: one assignment per GearItem ID per Loadout; SINGLE accepts one identity, LIST multiple distinct identities. Assignment must reference packed gear and respect compatibility. PackedItem alone owns quantity.
Consequences: identical units cannot occupy different slots; physical distribution is unknown. Equipped configurations can be identical despite different packed counts. Trunk excludes all assigned identities. Supersedes the earlier single-slot subtraction and quantitative allocation proposals. Distinct variants remain independently assignable.

## ADR-005 — User-owned GearItem definitions
Context: users need their own naming conventions and variants.
Decision: user-scoped case-insensitive name uniqueness, stable ID independent of name, backend ownership enforcement. Names are compared after lowercase conversion.
Consequences: separate users may use identical names. More rows are acceptable; enforce uniqueness at database level to avoid races. Preserve display capitalization. Whitespace normalization is recommended, not finalized. Exact ownership mapping remains open.

## ADR-006 — Free-form labels
Context: dedicated optional fields for colour, material and similar characteristics would cause schema growth; substring name searches are insufficient.
Decision: optional free-form string labels, represented as a set. No prescribed taxonomy or parsing of strings such as color:black. Backend handles label filtering.
Consequences: users can classify items flexibly; labels do not imply domain behaviour. Proposed persistence is JPA ElementCollection rather than separate columns or a Label entity. Normalization, AND/OR query semantics and exact mapping remain implementation proposals.

## ADR-007 — Immutable templates and historical loadouts
Context: reusable blueprints and historical memories must not change when drafts change.
Decision: create independent draft Loadouts from templates or scratch; export as new immutable templates; archived Loadouts are immutable.
Consequences: no overwrite or propagation to other loadouts. Protecting snapshots from later GearItem edits/deletion remains unresolved and deferred until needed.

## ADR-008 — Event lifecycle and overdue recovery
Context: events may be planned in advance or forgotten.
Decision: mandatory name/date, optional location, Loadout optional in draft and mandatory for archival. Complete past events archive automatically; incomplete past events remain editable and active with missing-data warning. Cancelled and archived events are immutable history. Past date changes require confirmation; natural passage of time does not. Overdue recovery allows attach-and-archive, cancel or go back.
Consequences: ARCHIVED does not assert attendance. Proposed representation: persisted DRAFT/ARCHIVED/CANCELLED and derived OVERDUE. Exact time cutoff, scheduling, completeness rules and cancellation effects remain open.

## ADR-009 — Vertical slice development
Context: backend-first development risks extended design work without visible progress.
Decision: implement small functional increments across UI, API, domain and persistence, keeping the application runnable. Functional UI before polish; implement only current needs; verify integration continuously; refactor incrementally; avoid speculative infrastructure.
Consequences: supersedes backend-first implementation order, not the architecture. A slice is complete when usable through UI and verified without breaking existing functionality.

## ADR-010 — Repository documentation as recovery source
Context: original design conversation was lost; chat context is not a reliable sole archive.
Decision: maintain DESIGN.md (current design), DECISIONS.md (rationale and consequences), DEVELOPMENT.md (workflow and checkpoint). Preserve original baseline as historical checkpoint rather than a second active specification.
Consequences: update documentation with related implementation changes; distinguish accepted, proposed, deferred and implemented. Repository source must be inspected to verify actual implementation.

## Pending decisions (not accepted specifications)

- GearItem edit/delete and historical snapshot protection.
- Label storage mapping, normalization and combined filtering semantics.
- Exact user identity, authentication/session mechanism and database constraints.
- Slot assignment persistence, assigned-entry removal and uncounted BB representation.
- Event timing, completeness, cancellation effects and transaction/concurrency handling.
- Weather integration and future inventory reconciliation.

Do not reopen these merely to complete documentation; resolve when a slice requires them.
