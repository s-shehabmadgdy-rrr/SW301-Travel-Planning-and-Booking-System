# SW301 Team 118 — Phase 2 documentation

The original teammates' UML diagram sources are retained verbatim, only moved into the folders below. The refined class diagram and Shehab integration notes have been updated to reflect the final merged Java code.

| Deliverable | Files | Contributor |
| --- | --- | --- |
| Refined class diagram | `uml/class/RefinedClassDiagram.puml` | Shehab (integration) |
| Registration, login, destination search sequence diagrams | `uml/sequence/Maya_SequenceDiagrams.md`, `login.png`, `registration.png`, `search.png` | Maya |
| Hotel booking and cancellation sequence diagrams | `uml/sequence/Abdel_HotelBooking.md`, `Abdel_CancelBooking.md` | Abdelrhman |
| Booking state diagram | `uml/state/Abdel_BookingState.md` | Abdelrhman |
| Create trip sequence diagram | `uml/sequence/Yaseen_CreateTrip.mmd` | Yaseen |
| Add activity sequence diagram | `uml/sequence/Yaseen_AddActivity.mmd` | Yaseen |
| Trip state diagram | `uml/state/Yaseen_TripState.mmd` | Yaseen |
| Design-to-code mapping and UI integration | `DESIGN_TO_CODE_MAPPING.md`, `SHEHAB_UI_AND_INTEGRATION.md` | Shehab |

## Notes

- The Java-only UI is implemented in `src/main/java/com/team118/travel/ui/MainWindow.java`.
- The UML diagrams are editable source files. `.puml` uses PlantUML and `.mmd` uses Mermaid; GitHub can preview the image files directly.
- Use `scripts/test.ps1` and then `scripts/run.ps1` for final demonstration checks.
- The booking state and trip state diagrams are conceptual models; trip status is derived from dates, not persisted as an explicit field.
