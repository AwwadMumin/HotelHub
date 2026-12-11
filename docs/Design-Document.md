# HotelHub - Design Document

**Course:** Advanced Software Engineering  
**Language:** Java 17  
**Purpose:** Console hotel booking system with room inventory, pricing, payments, housekeeping, reports and reversible receptionist commands.  
**Team:** Nada Nour and Mu'min Awwad

## 1. Architecture

`hotelhub.Main` is the composition root. It loads `rooms.txt`, creates in-memory repositories, adapts the payment SDKs, registers separate notification listeners and an audit log, and injects dependencies into the services and console menu. The manager menu can adjust the injected clock for date-sensitive demonstrations. The model and service code use Java types and interfaces rather than a framework.

Bookings keep their quoted total at creation time, so changing the active pricing strategy affects only new bookings. A PENDING booking reserves its dates from the moment it is created, so no room can be double-booked; cancelling it releases the dates. Only CONFIRMED, CHECKED_IN and CHECKED_OUT bookings count toward occupancy. Monthly revenue is attributed to the month of check-in; occupancy nights are prorated across the months they overlap. A stay is a half-open date interval: check-in is included and check-out is excluded. The repository layer is in-memory and can be replaced behind the same interfaces. Each booking state decides its valid transitions; arbitrary state jumps are unavailable.

## 2. UML class diagram

The rendered package and class overview is [HotelHub_Overview.png](diagrams/rendered/HotelHub_Overview.png), generated from editable [HotelHub.puml](diagrams/HotelHub.puml). [HotelHub_Details.png](diagrams/rendered/HotelHub_Details.png) records the factory field association, adapter-to-SDK associations, and scenario helper classes. [HotelHub_Support.png](diagrams/rendered/HotelHub_Support.png) records the supporting price decorators, data classes, events, enums and exception classes. Focused UML diagrams map each of the eight pattern implementations to its roles. The diagrams intentionally omit vendor SDK internals because those supplied stubs are not modified by HotelHub.

![HotelHub package and class overview](diagrams/rendered/HotelHub_Overview.png)

![HotelHub factory, adapter, and scenario detail classes](diagrams/rendered/HotelHub_Details.png)

![HotelHub support classes](diagrams/rendered/HotelHub_Support.png)

## 3. Pattern decisions

### Factory Method - room creation

- **Problem:** Parse room types from configuration without putting construction rules in the file loader.
- **Participants:** `RoomLoader` delegates to `RoomFactoryRegistry`, which selects `SingleRoomFactory`, `DoubleRoomFactory`, or `SuiteRoomFactory`; each concrete factory creates its matching room product.
- **Without it:** The loader would contain type-based construction branches and would need editing for every room type.
- **Trade-off:** The type registry must be configured when adding a room type. This keeps parsing separate from concrete room classes.
- **UML roles:** the Factory Method diagram below maps our classes to the pattern roles.

![HotelHub Factory Method diagram](diagrams/rendered/HotelHub_Factory.png)

### Builder - booking creation

- **Problem:** A booking has required guest, room and date fields plus several optional extras and a note.
- **Participants:** `BookingBuilder` builds `Booking` and validates that required values exist.
- **Without it:** Call sites would need long constructors or partially initialized bookings.
- **Trade-off:** The builder adds a small amount of code, but makes optional choices clear and keeps creation validation in one place.
- **UML roles:** the Builder diagram below maps our classes to the pattern roles.

![HotelHub Builder diagram](diagrams/rendered/HotelHub_Builder.png)

### Strategy - pricing and refunds

- **Problem:** Prices and refund amounts vary by active policy and should be replaceable at runtime.
- **Participants:** `PricingPolicy`, `StandardPricingPolicy`, `RamadanPricingPolicy`; `RefundPolicy`, `StandardRefundPolicy`, `GoldRefundPolicy`, `MembershipRefundPolicy`; `VatPolicy`, `StandardVatPolicy`. `MembershipRefundPolicy` picks the refund strategy configured for the guest's membership level (GOLD → `GoldRefundPolicy`) and falls back to `StandardRefundPolicy`, so no class checks the level with an `if`.
- **Without it:** Seasonal, membership and Ramadan rules would be interwoven with booking and payment code.
- **Trade-off:** Each policy is a separate class. A new policy needs a class and wiring, while existing booking totals remain stable.
- **UML roles:** the Strategy diagram below maps our classes to the pattern roles. VAT is a separate calculation after pricing strategy selection.

![HotelHub Strategy diagram](diagrams/rendered/HotelHub_Strategy.png)

### Decorator - optional price extras

- **Problem:** Extra bed, airport pickup and late checkout can be combined without adding a subclass for every combination.
- **Participants:** `PriceCalculator`, `BasePriceCalculator`, `PriceDecorator`, `ExtraBed`, `OneTimeExtra`, `AirportPickup`, `LateCheckout`.
- **Without it:** The calculator would grow conditionals for every possible combination of extras.
- **Trade-off:** Decorators can be wrapped in different orders; each one must preserve the calculation contract. All listed extras are additive, so order does not change the subtotal. Airport pickup and late checkout both reuse `OneTimeExtra`.
- **UML roles:** the Decorator diagram below maps our classes to the pattern roles.

![HotelHub Decorator diagram](diagrams/rendered/HotelHub_Decorator.png)

### Adapter - payment providers

- **Problem:** The supplied SDKs have incompatible APIs and error formats.
- **Participants:** `PaymentService` (client), `PaymentGateway` (target), `PayFastAdapter` and `GlobalPayAdapter` (adapters), and provider SDK classes (adaptees).
- **Without it:** Service code would know SDK-specific error codes, exceptions, units and call signatures.
- **Trade-off:** Adapters must translate each SDK's behavior. The receipt retains the provider so refunds go through the original provider.
- **UML roles:** the Adapter diagram below maps our classes to the pattern roles.

![HotelHub Adapter diagram](diagrams/rendered/HotelHub_Adapter.png)

### State - booking lifecycle

- **Problem:** Pay, check-in, check-out, cancellation and no-show are allowed only from specific lifecycle states.
- **Participants:** `BookingState`, `States`, `PendingState`, `ConfirmedState`, `CheckedInState`, `CheckedOutState`, `CancelledState`, and `NoShowState`; `Booking` delegates lifecycle calls to its current state.
- **Without it:** Transition rules would be scattered across service and UI conditionals.
- **Trade-off:** State changes require updating state behavior. Each state has a separate source file; `States` only exposes shared state instances. `Booking` owns transition changes and accepts only valid forward and command-undo transitions.
- **UML roles:** the State diagram below maps our classes to the pattern roles.

![HotelHub State diagram](diagrams/rendered/HotelHub_State.png)

### Observer - booking events

- **Problem:** Email/SMS notices, housekeeping and audit output must react to booking changes without making the booking know concrete listeners.
- **Participants:** `BookingEventPublisher`, `SimpleBookingEventPublisher`, `BookingEventListener`, `ConsoleEmailListener`, `ConsoleSmsListener`, `ConsoleHousekeepingListener`, `ConsoleAuditListener`, and `AuditLog`.
- **Without it:** Booking lifecycle code would call each notification channel directly and become coupled to those channels.
- **Trade-off:** The publisher catches failures per listener and continues delivery; the configured error handler reports listener failures without interrupting the booking operation. `ConsoleHousekeepingListener` informs housekeeping of each check-out, but `CheckOutCommand` creates the cleaning task itself through `HousekeepingService`. We kept that call direct because undoing a check-out must remove the same task, and a listener cannot tell an undo apart from a new event.
- **UML roles:** the Observer diagram below maps our classes to the pattern roles.

![HotelHub Observer diagram](diagrams/rendered/HotelHub_Observer.png)

### Command - receptionist undo and redo

- **Problem:** Receptionists need multi-level undo/redo, including checkout rollback of room state and housekeeping work.
- **Participants:** `Command`, `CreateBookingCommand`, `PayBookingCommand`, `CheckInCommand`, `CheckOutCommand`, `CancelBookingCommand`, and `CommandHistory`.
- **Without it:** Previous values and side effects would be difficult to restore consistently.
- **Implementation:** `CommandHistory` executes each command before adding it to history. Concrete commands own forward and reverse behavior. Execution, undo, and redo each create a distinct audit entry; redo invokes the command's state-aware `execute` method.
- **Trade-off:** Each reversible operation needs paired forward and reverse behavior. A cancellation with a paid refund cannot be undone because the payment provider cannot be rolled back safely. Undoing a cancellation or a no-show first checks that the room is still free for those dates, so an undo never double-books a room.
- **UML roles:** the Command diagram below maps our classes to the pattern roles.

![HotelHub Command diagram](diagrams/rendered/HotelHub_Command.png)

## 4. Acceptance scenarios

The console option **Run acceptance scenarios** executes the 24 scenarios from Appendix A plus five regression cases (29 total). Each harness loads rooms through `RoomLoader` from `rooms.txt`; Y1-Y3 use the real SDK adapters, while other cases use deterministic fake gateways. Notification checks (L5, L7) subscribe the real email, SMS, housekeeping and audit listeners and count what they send. It prints expected and actual values for P1-P5, Y1-Y3, R1-R5, L1-L9 and U1-U7, and prints the reason under every rejected case (Y2, L1, L3, L4, L8, U3). The added cases check past check-in, blocked-undo stack behavior, refunded cancellation, an overlapping pending booking, and cancellation-undo conflicts.

| ID | Scenario | Expected result |
|---|---|---|
| U4 | After checking out one booking, create and pay for a newer booking. Undo is refused for the payment and creation; the next undo reaches the earlier check-out. | The earlier booking returns to `CHECKED_IN`; rejected undo attempts do not skip or trap the history stack. |

The Suite charges 150 per night plus 30 per night for butler service and a one-time 25 welcome basket. A single VAT policy applies the 16% factor after either pricing strategy. Short demo booking IDs such as `B1` are generated sequentially within the running process. The default payment provider is read in `Main` from `HOTELHUB_PAYMENT_PROVIDER` (default `PAYFAST`).

## 5. Part A - legacy diagnosis

The diagnosis below is based on the `legacy-hotel` source in `HotelHub_Starter.zip`.

| # | File/method | Problem | Principle or smell | Consequence |
|---|---|---|---|---|
| 1 | `HotelManager.bookRoom` | One method validates input, selects a room, prices a stay, persists it, sends email and prints a receipt. | SRP | A pricing or notification change risks breaking unrelated booking steps. |
| 2 | `HotelService`; `HousekeepingStaff` | The interface combines booking, cancellation, cleaning, reporting and promotions; housekeeping throws for booking methods and leaves others empty. | ISP | Role implementations inherit methods they do not need and must use exceptions or no-op bodies. |
| 3 | `HotelManager.bookRoom` | `instanceof MaintenanceRoom` and a `switch` on room type control selection and prices. | OCP; type-check branching | Adding a room type requires editing the central booking method and can miss one pricing path. |
| 4 | `MaintenanceRoom.getPrice/setPrice` | The subclass throws from base-class price methods. | LSP | Code accepting `Room` cannot safely use every `Room` subtype; the manager needs a special-case skip. |
| 5 | `HotelManager` fields | The manager constructs `MySqlDatabase` and `EmailSender` directly. | DIP; hidden dependencies | The service is coupled to infrastructure and is harder to replace or isolate. |
| 6 | `HousekeepingStaff.manager` | Housekeeping depends on concrete `HotelManager`, which exposes far more capability than cleaning requires. | DIP; tight coupling | A small housekeeping task cannot be reused with a different service implementation. |
| 7 | `HotelManager.bookings`, `cancelBooking`, `isBooked` | Booking fields are packed into comma-separated strings and repeatedly parsed by numeric indexes. | Primitive obsession; fragile representation | Field ordering changes silently corrupt reads; guest names or fields containing commas break parsing. |
| 8 | `Room.price`; `HotelManager.bookRoom/cancelBooking` | Prices, totals and refunds use `double`. | Money as `double` | Binary floating-point rounding can produce inaccurate totals and refunds. |
| 9 | `HotelManager.bookRoom/cancelBooking` | Prices, VAT, discounts and refund rates are magic numbers; VIP status is inferred from a `VIP:` name prefix. | Magic numbers; primitive obsession | Policy changes require editing business code, and a display name is incorrectly used as membership data. |
| 10 | `HotelManager.isBooked` | A room is treated as unavailable for every future date once any booking exists. | Incorrect availability model | Valid non-overlapping stays are rejected; the system cannot enforce date-range overlap rules correctly. |
| 11 | `HotelManager.cancelBooking` | Refund percentages depend on VIP name and total nights, not days remaining until check-in or membership level. | Business-rule defect; misplaced policy | Refunds disagree with the stated cancellation rules, including for short stays and near-term cancellations. |
| 12 | `Room.clean`; `HotelManager.cleanRoom` | `clean` is a public mutable field, and cleaning does not validate lifecycle state or create/complete a task. | Encapsulation; incomplete domain model | Any caller can change room readiness without preserving housekeeping rules. |
| 13 | `HotelManager.generateMonthlyReport` | The report sums every current booking and has no month filter or refund subtraction. | Incorrect report logic; SRP | Monthly revenue and booking counts can be wrong. |

### Three examples and how the rebuild addresses them

**Room type branching** in `HotelManager.bookRoom`:

```java
if (r instanceof MaintenanceRoom) continue;
switch (roomType) { case "DOUBLE": total += 10 * nights; break; /* ... */ }
```

The rebuild creates room products through one factory per room type, selected by `RoomFactoryRegistry`; room subclasses own their base charges, and optional extras use price decorators. The booking service asks room/policy objects to do the work instead of checking room types.

**Hidden infrastructure construction** in `HotelManager`:

```java
private MySqlDatabase db = new MySqlDatabase();
private EmailSender email = new EmailSender();
```

The rebuild wires repositories, payment adapters, an audit log and separate event listeners in `Main`. `HotelService` is a small facade over `BookingService`, `PaymentService`, `HousekeepingService`, and `ReportService`. `BookingService` owns lifecycle use cases and receives `CommandHistory` by injection. Notification listeners subscribe to booking events; listener failures are reported individually while delivery continues to the remaining listeners.

**Bookings stored as strings and money as floating point** in `HotelManager`:

```java
Map<Integer, String> bookings = new HashMap<>();
double total = Double.parseDouble(row.split(",")[4]);
```

The rebuild stores `Booking` objects through a `BookingRepository`; `Money` wraps `BigDecimal`, and `Guest`, `Email` and `DateRange` carry validated domain data.

## 6. Team contribution

**Mu'min Awwad:** Maven project skeleton, the shared contracts and the main menu wiring; the value objects `Money`, `DateRange`, `Email` and `Guest`; the State pattern (booking lifecycle), the Builder (`BookingBuilder`), the repositories and `BookingService`, and the Command pattern with multi-level undo/redo and the receptionist menu (pull requests #2-#6). In review he made pending bookings reserve their dates, split the refund rules into separate strategies, made the acceptance runner use the real notification listeners and print rejection reasons, and brought the class diagrams in line with the code.

**Nada Nour:** room types and the Factory Method loader; the pricing and refund strategies, the price decorators and VAT; the payment adapters and provider switching; the Observer listeners, housekeeping and the monthly report; the manager and housekeeping menus and the acceptance-scenario runner. She integrated both members' work into one application (pull request #7), reworking the State, Builder and Command code to fit the shared services, and wrote the design document and the UML diagrams.

## 7. AI usage statement

We used an AI assistant (Claude) as a tool during the project. The work split, the choice of each design pattern and the order of the work were our decisions, and each of us worked on our own patterns on feature branches.

We used the assistant to:

- explain a pattern or a requirement when we were unsure how it applied to HotelHub;
- debug problems and suggest code changes, which we reviewed before keeping them;
- review the finished code against the project description. This review found issues such as pending bookings not reserving their dates and a no-show undo that could double-book a room. The fixes were made in pull requests #8 and #9, and we reviewed and merged them;
- keep the UML diagrams and this document consistent with the code, and improve the wording of the report.

Every change was compiled and checked against the unit tests and the acceptance scenarios before it was merged. We can explain every class in the system and modify any part of it.

