# Loadout Manager — Architecture & Domain Design Baseline

**Recovery checkpoint:** 2026-12-17 · **Status:** design baseline, not implementation specification

## 1. Purpose and recovery instructions

The application plans equipment for airsoft events and preserves historical event configurations as memories. It is not a live inventory or consumption tracker. Users can reconcile equipment manually against the original packing plan after an event. Future versions may track taken versus returned gear separately.

Use this document to recover design intent, compare the repository with the target model, and continue discussion one concept at a time. Accepted requirements take precedence over older examples. Proposed rules and unresolved decisions below must not be silently promoted to requirements.

## 2. Current repository map (observed)

Repository: `zoleman/airsoft-loadout-manager`, branch `main`. GitHub tree retrieved for this checkpoint: `75ed297adf73acc69b2d041774bafb89e3286a3c` (tree SHA, not commit SHA). Earlier Work review referenced commit `329f4508`. Stack reported by that review: Java 21, Spring Boot, JPA, PostgreSQL, Maven; React, TypeScript, Vite. The current tree was checked, but source contents and builds were not reverified for this checkpoint.

```text
.
├── .gitignore
├── README.md
├── struct.png
├── backend/
│   ├── .gitattributes, .gitignore
│   ├── .mvn/wrapper/maven-wrapper.properties
│   ├── docker-compose.yml
│   ├── mvnw, mvnw.cmd, pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/loadoutmanager/
│       │   │   ├── LoadoutManagerApplication.java
│       │   │   ├── api/
│       │   │   │   ├── gear/ (GearItemController, GearItemRequest)
│       │   │   │   ├── health/ (HealthController, HealthResponse)
│       │   │   │   └── loadout/ (LoadoutTemplateController, LoadoutTemplateRequest)
│       │   │   ├── domain/
│       │   │   │   ├── gear/ (GearItem, GearItemService)
│       │   │   │   ├── health/ (HealthService)
│       │   │   │   └── loadout/ (LoadoutTemplate, LoadoutTemplateService,
│       │   │   │                SlotCategory, SlotType)
│       │   │   └── infrastructure/persistence/
│       │   │       ├── GearItemRepository.java
│       │   │       └── LoadoutTemplateRepository.java
│       │   └── resources/application.properties
│       └── test/java/com/loadoutmanager/LoadoutManagerApplicationTests.java
└── frontend/
    ├── .gitignore, README.md, eslint.config.js, index.html
    ├── package.json, package-lock.json
    ├── tsconfig.app.json, tsconfig.json, tsconfig.node.json, vite.config.ts
    ├── public/ (favicon.svg, icons.svg)
    └── src/
        ├── App.tsx, App.css, index.css, main.tsx
        └── assets/ (hero.png, react.svg, vite.svg)
```

All parenthesized Java names denote `.java` files. Earlier Work review reported that templates currently use a `Set<GearItem>` and that GearItem/SlotType already exist. Exact fields and endpoint contracts need source verification. No dedicated Event, Loadout, or PackedItem source file appears in the retrieved tree. The new slot taxonomy supersedes the old one; do not assume it has been implemented.

Repository image reference: [struct.png](https://github.com/zoleman/airsoft-loadout-manager/blob/main/struct.png). Binary contents were not retrieved; the original picture is not embedded. Conversation diagrams are reconstructed below as portable Markdown diagrams, not original screenshots.

## 3. Architectural constraint — accepted

**React = prompt → render. Backend = validate → decide → mutate → calculate → DTO.**

React sends user intent and filter/sort parameters, renders the returned projection, and handles only minimal presentation/input state. No client-side domain rules, validation decisions, quantity arithmetic, or reconstruction of domain projections. Backend owns state, invariants, filtering, mutations and projection construction. DTOs carry results.

```mermaid
sequenceDiagram
 participant R as React
 participant B as Backend
 R->>B: Request view or change quantity by delta
 B->>B: Validate, mutate if needed, calculate projection
 B-->>R: Result DTO
 R->>R: Render response
```

Design preferences: simplicity, cohesion, loose coupling, explicit domain state, SOLID, iterative prototyping. Do not introduce inheritance, separate services or persistence representations solely for speculative flexibility. Existing repository is a monorepo with layered backend; future deployment topology is not decided.

## 4. Domain map

```mermaid
flowchart TD
 G[GearItem definition] --> P[PackedItem: reference and quantity]
 P --> L[Loadout]
 T[Immutable LoadoutTemplate] -->|copy into independent draft| L
 L -->|export as new blueprint| T2[New immutable template]
 E[Event] -->|zero or one in draft; one for archival| L
 L --> PV[Packed View]
 L --> EV[Equipped View]
 L --> TV[Trunk View]
```

### GearItem — accepted core

Reusable self-contained gear definition: ID (primary key), name (unique for player identification), description, and worn-slot compatibility where applicable. Quantity is not intrinsic to GearItem. Food and camping items have no worn slot. Exact uniqueness scope (per user or global), representation of packed-only categories and compatibility field are still open.

Preferred candidate: one GearItem entity with slot classification rather than empty subclasses. Inheritance is not justified by classification alone; category-specific state or behavior could justify reconsideration. Earlier alternatives included a GearCategory mapping and allowed-slot sets; neither is approved. Slot-specific validation belongs to the slot/domain policy. Weather tags such as COLD and WET are a prospective requirement, with representation undecided. Helmet accessories require a populated head slot (whether a hat qualifies remains open).

### PackedItem — accepted

```text
GearItem (reusable definition)
    ↑ reference
PackedItem
    gearItem
    quantity
    ↑ owned by
Loadout / PackedGear
```

Quantity is the planned number of units brought, not a live count. Aggregate by GearItem ID, not display name. Different definitions have distinct IDs even if similar. One PackedItem per GearItem per loadout is the canonical model. Positive integer quantity for countable items; zero removes the entry. Create the PackedItem immediately on first addition, then increment/decrement it; do not store repeated references during planning and aggregate at finalization.

Engineering rationale: explicit relationship state, separation of intrinsic item data from loadout-specific state, canonical representation, reduced redundancy and serialization overhead, stronger aggregate invariants. Individual physical-instance identity is outside current scope.

BBs are explicitly not quantity-tracked; users may name the type/weight. How to represent the absence of quantity without violating the countable-item invariant remains open. Food/drinks need no nutritional or volume tracking; reminders can be supplied when relevant. Consumables are not decremented during play.

## 5. Worn slot taxonomy — accepted

Slots are logical equipment roles, not precise physical mounting locations. Slot owns cardinality and requiredness. The following supersedes earlier enum lists.

| Slot | Cardinality | Required | Meaning |
|---|---|---|---|
| FEET | Single | Yes | Footwear |
| PANTS | Single | Yes | Pants |
| SHIRT | Single | Yes | Shirt |
| CHEST | Single | No | Armor/load-bearing equipment |
| GLOVES | Single | No | Gloves |
| HEAD | Single | No | Helmets/hats |
| EYES | Single | Yes | Eye protection |
| BACKPACK | Single | No | Backpack |
| PRIMARY | Single | Yes | Primary equipment role |
| SECONDARY | Single | No | Secondary equipment role |
| SIDEARM | Single | No | Sidearm role |
| BELT | List | No | Multiple belts possible |
| JOINT_PROTECTION | List | No | Knee/elbow protection |
| FACE | List | No | Masks, scarves, balaclavas |
| EARS | List | No | Ear equipment |
| HELMET_ACCESSORIES | List | No | Helmet accessories |
| CAMO | List | No | Camouflage equipment |
| INSULATION | List | No | Cold/wet/wind protection |
| POUCHES | List | No | Carry pouches, excluding backpack |
| AMMO | List | Yes | Ammunition category |
| MISC | List | No | Batteries, CO2, gas, maps, watch, GPS, phone, compass |
| MAGAZINES | List | No | Magazine category |
| OPTICS | List | No | Non-helmet optics |
| RADIO | List | No | Radios |

FOOD, CAMP and CAR_TRUNK are **not slots**. Food and camping gear are packed-only. Required slots are completeness rules, not a requirement that every draft be complete at every edit. Exact archival validation remains open.

## 6. Packed, Equipped and Trunk projections

Accepted: Packed View always contains all planned items and full planned quantities. Equipped View identifies items assigned to worn slots. Trunk View is derived from packed gear minus equipped gear, not a literal physical inventory. No independent persisted trunk collection. No consumption accounting. A list assignment indicates participation, not how many units are physically carried.

```text
PackedGear (authoritative plan)
  ├─ Packed View: all entries
  ├─ Equipped View: assigned entries
  └─ Trunk View: derived remainder / unassigned entries
```

For example, CO2 ×20 assigned to MISC remains ×20 in Packed View and is absent from Trunk View even if half is physically in the car. The same applies to a stack of magazines. At the end of the event, Packed View is the reconciliation reference. Distinct helmet IDs not assigned to HEAD remain in Trunk View.

### Single-slot duplicate edge case — preferred proposal, not fully locked

Three identical helmets share one PackedItem with quantity 3. HEAD can contain only one. Proposed rule: slot cardinality determines projection semantics, without polymorphism or a persisted equipped quantity.

| Assignment | Packed View | Equipped View | Trunk View |
|---|---|---|---|
| None | Helmet ×3 | — | Helmet ×3 |
| HEAD (single) | Helmet ×3 | Helmet ×1 | Helmet ×2 |
| MISC (list), CO2 ×20 | CO2 ×20 | CO2 (assigned) | — |

```text
if unassigned: trunkQuantity = packedQuantity
else if SINGLE: trunkQuantity = packedQuantity - 1
else if LIST: trunkQuantity = 0
```

Backend computes the projection. Earlier proposals: optional EquippedItem.quantity, explicit quantity behavior metadata, or pure binary membership. The single/list rule is the preferred candidate; list slots with duplicate non-consumables (especially BELT) still need stress-testing. Whether Equipped View displays the full planned count or only an assignment label for lists is not settled. Do not persist a redundant worn boolean if assignment membership already expresses it. Exact assignment entity/foreign key representation is open.

## 7. LoadoutTemplate and Loadout — accepted lifecycle

Template is an immutable blueprint. Create multiple templates rather than edit or overwrite an existing one. Draft Loadout can be created from scratch or copied from a template. It owns independent packed entries and equipped assignments. Exporting a configured loadout creates a new immutable template. Changes never propagate back to the original template or other loadouts.

```mermaid
flowchart LR
 T[Template A] --> L1[Draft Loadout 1]
 T --> L2[Draft Loadout 2]
 L1 -->|modify independently| L3[Configured draft]
 L3 -->|export| T2[Template B]
 L3 -->|event archival| H[Immutable historical Loadout]
```

Template 1 → many Loadouts; a Loadout may have no source template. Event 1 → 1 Loadout when archived; draft may have none. A finalized loadout is an immutable historical snapshot. How to protect snapshots from later GearItem edits/deletion is unresolved.

## 8. Event — accepted requirements

Event represents an airsoft game and a historical memory. It can be drafted months in advance, independently of a Loadout. Name and date are mandatory; location optional; Loadout optional while draft, mandatory for successful archival. Location/date provide context for a planned weather widget; weather itself need not be stored on Event.

| State | Mutable | List | Persistence proposal |
|---|---|---|---|
| DRAFT | Yes | Active | Persisted |
| OVERDUE | Yes | Active | Derived from date/status |
| ARCHIVED | No | History | Persisted |
| CANCELLED | No | History | Persisted |

One Event entity with lifecycle status is preferred over separate EventDraft and Event types. Date passing triggers automatic archival when required data is complete. If incomplete, keep Event editable in active list, notify user on opening, identify missing data and offer recovery. Do not fabricate an empty Loadout or archive an incomplete Event. Cancellation is terminal and historical; it does not require a Loadout. ARCHIVED does not assert actual attendance.

```mermaid
flowchart TD
 D[Editable DRAFT] --> P{Date passed?}
 P -->|No| D
 P -->|Yes| C{Required data complete?}
 C -->|Yes| A[ARCHIVED: Event and Loadout immutable]
 C -->|No| O[OVERDUE: editable draft]
 O -->|Go back / prepare loadout| O
 O -->|Attach loadout with confirmation| A
 O -->|Cancel| X[CANCELLED: immutable history]
 O -->|Reschedule to future| D
 D -->|Cancel| X
```

### Date editing

All draft fields remain editable, including overdue dates. Future→future stays draft; past→future removes overdue condition; future→past incomplete remains overdue; future→past complete archives. Manually setting a past date requires confirmation before mutation, allowing back-out. Natural passage of time archives automatically without confirmation. Backend reevaluates eligibility on relevant changes. User-initiated irreversible transitions require explicit confirmation.

### Proposed overdue message and UI mockup

```text
┌──────────────────────────────────────────────────────────┐
│ ⚠ This event has already passed                          │
│                                                          │
│ This event cannot be archived because some mandatory     │
│ information is missing.                                  │
│                                                          │
│ Missing information: Loadout                             │
│                                                          │
│ Attaching a Loadout will finalize and archive this Event. │
│ Neither the Event nor its attached Loadout will be        │
│ editable afterwards.                                    │
│                                                          │
│ [ Attach Loadout and archive ]                           │
│ [ Cancel Event ]                                         │
│ [ Go back ]                                              │
└──────────────────────────────────────────────────────────┘
```

Go back must allow the user to prepare a Loadout without losing the Event. The missing-data list is supplied by backend. This is the recovery/pity mechanic for forgotten events.

Proposed date confirmation copy (new wording for this document, not approved UI text):

> The selected date has already passed. If all required information is present, saving will archive this Event and its Loadout permanently. Otherwise, the Event will remain editable until the missing information is supplied. Continue?

Actions: Confirm date change / Go back.

## 9. Open decisions and implementation gaps

| Topic | Question / next step |
|---|---|
| GearItem classification | SlotType field vs separate classification; packed-only items; unique-name scope; weather tags |
| Quantity | Representation for uncounted BBs; zero/negative mutation rules |
| Equipped assignments | Final reference model; single/list projection rule; duplicate belts and other non-consumables |
| Slot validation | When mandatory slots are enforced; whether attachment of an incomplete Loadout is sufficient for archival |
| Snapshot integrity | Copy/version GearItem definitions or another mechanism to preserve historical names/descriptions |
| Event timing | Date-only vs start/end time, timezone, multi-day events, exact cutoff, automatic archival mechanism |
| Cancellation | What happens to an attached draft Loadout on cancellation; whether it is frozen or reusable |
| Event recovery | Confirmation and atomicity when attaching a loadout or editing date; concurrency with automatic archival |
| Persistence/API | IDs, ownership, DTO contracts, transactions, database constraints, migration from existing template model |
| Security | Authentication, authorization and user isolation not yet designed |
| Weather | Provider, location format, forecast availability, warnings, tag validation |
| Other features | Accounts, editor, chat, maps mentioned in earlier Work reconstruction; scope not approved here |
| Testing | Verify repository source/builds; test domain invariants, lifecycle transitions, projection consistency |

## 10. Recovery acceptance examples

- Adding the same countable GearItem twice creates one PackedItem with quantity 2, not duplicate definitions.
- Removing the final unit removes the entry; handling assigned entries must be defined before implementation.
- Packed View is unaffected by slot assignment or consumption during play.
- Packed-only food/camping equipment cannot occupy a worn slot.
- A list-slot assignment is not a claim about physical distribution.
- Under the preferred single-slot rule, three identical helmets with one assigned leave two in Trunk View.
- Template instantiation and export never mutate an existing template.
- A complete past Event becomes immutable; an incomplete past Event stays active and editable.
- Cancelling an overdue Event preserves it in history.
- Rescheduling an overdue draft into the future removes the overdue condition.
- A manually selected past date is not committed until confirmed.
- React receives backend-calculated projections after reads and mutations; no duplicated domain logic.

## 11. Checkpoint limitations

This is a consolidated recovery map, not a verbatim transcript or source-code backup. Diagrams reproduce the substantive concepts discussed, including superseded alternatives in prose; they are not pixel-identical copies of chat visuals. The deleted original conversation and full Work transcript were not recovered in this turn. Repository binary images were not downloaded. No repository files were modified, and no build or tests were run. Keep this Markdown file alongside a versioned repository backup; update it after each accepted design decision.
