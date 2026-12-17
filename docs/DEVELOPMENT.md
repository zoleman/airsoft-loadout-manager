# Loadout Manager — Development workflow and checkpoint

Checkpoint: 2026-12-17. Companion documents: [DESIGN.md](DESIGN.md), [DECISIONS.md](DECISIONS.md).

## Accepted workflow — Vertical Slice Development

Instead of completing entire architectural layers independently, implement small, functional increments across the full stack. Each iteration produces something visible, usable and testable.

Architectural boundaries remain unchanged. React handles interaction and rendering; the backend owns business logic, validation and state.

- Functional UI before polished UI.
- Implement features only when the current slice requires them.
- Verify frontend–backend integration continuously.
- Refactor incrementally.
- Avoid implementing speculative infrastructure.
- Maintain a runnable application throughout development.

```mermaid
flowchart LR
 U[UI interaction] --> A[API / DTO] --> D[Domain / service] --> P[Persistence]
 P --> D --> A --> R[UI renders result]
```

A completed slice is usable through the UI, integrated across required layers and verified without breaking existing functionality. Prefer small changes and tests; do not generate the entire backend first.

## Current implementation checkpoint

- [x] Initial repository scaffold observed: Spring Boot backend and React/Vite frontend.
- [x] Architecture and domain baseline recovered.
- [x] GearItem source revision reviewed; design decisions established.
- [x] Vertical slice workflow accepted.
- [x] Consolidated documentation prepared locally for review.
- [ ] Commit documentation to repository.
- [ ] Verify current builds and health endpoint.
- [ ] Implement application shell.
- [ ] Implement user registration.

No application code was changed during the design discussion or consolidation. Repository tree and GearItem source were retrieved earlier; builds and tests have not been run. Existing source does not yet implement the revised GearItem design. See DESIGN.md for the observed tree and source details.

## Proposed roadmap (order can evolve)

| Slice | Backend | Frontend | Status |
|---|---|---|---|
| 0 Application shell | Verify existing health endpoint | Welcome, routing, basic layout | Next |
| 1 Registration | User entity, persistence, registration | Registration form | Planned |
| 2 Login | Basic authentication, session, ownership | Login/logout | Planned |
| 3 Dashboard | User context | Navigation and feature entry points | Planned |
| 4 Gear creation | Revised GearItem, validation, DTO, persistence | Create form | Planned |
| 5 Gear collection | Retrieval and filtering | List/search | Planned |
| 6 Gear management | Update/delete rules | Details/editing | Planned |
| 7 Loadout | PackedItem and Loadout | Editor | Planned |
| 8 Slot assignment | Invariants and projections | Packed/Equipped/Trunk views | Planned |
| 9 Templates | Create/retrieve immutable templates | Template management | Planned |
| 10 Events | Lifecycle and recovery | Event management/history | Planned |

Basic registration/login and create/view/edit navigation are requested. Proposed baseline security: hash passwords, enforce backend ownership, do not trust client-supplied identity. Advanced MFA/OAuth/recovery/verification can wait; exact mechanism is not yet selected. Do not expose an insecure prototype publicly.

## Preliminary UI wireframes (not finalized)

```text
Welcome to Loadout Manager
[ Login ]  [ Register ]
```

```text
Loadout Manager                         Profile
Dashboard
Manage your equipment, loadouts and events.
+----------------------+----------------------+
| Gear                 | Loadouts             |
| Equipment collection | Plan your equipment  |
| View      + Create   | View      + Create   |
+----------------------+----------------------+
| Templates            | Events               |
| Reusable configs     | Upcoming and history |
| View      + Create   | View      + Create   |
+----------------------+----------------------+
```

## Next slice — Application shell

Proposed acceptance: existing backend starts and health endpoint responds; frontend starts; welcome screen and login/register entry points render; basic routing works; frontend can communicate with backend. Registration functionality belongs to the next slice. Verify existing source/configuration before changing it. No speculative UI framework or deployment infrastructure required.

## Deferred GearItem refactoring checklist

When the gear creation slice arrives: remove storageOnly; add description, labels and ownership; update request validation; introduce response DTO; remove domain service dependency on API request; enforce owner-scoped normalized name uniqueness; preserve compatibility set; test persistence and endpoint integration. Do not implement historical snapshot machinery before a concrete requirement, but record its unresolved risk.

## Documentation and recovery

Update DESIGN.md when accepted design changes; append significant decisions or supersessions to DECISIONS.md; update this checkpoint after each slice. Commit documentation with related code. Keep the original loadout-manager-baseline.md as a historical artifact outside the active specification (or in version history).

To recover: read DESIGN.md, then DECISIONS.md, then this document; inspect actual repository source and build/test status; resume the next incomplete slice. Treat proposals and deferred issues as unresolved, not as implementation instructions. Do not rely on chat memory as the sole source of truth.

Documentation synchronization reminders following accepted decisions and implementation progress.

## Documentation format

Unless otherwise stated, Markdown is expected

## Branch development strategy

Feature-branch development