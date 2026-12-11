# HotelHub

A console-based rebuild of the Nablus Grand Hotel booking system in object-oriented Java. Final project for Advanced Software Engineering, An-Najah National University.

> **Status:** The console application is complete. With JDK 17 the source compiles, all 16 JUnit tests pass, and **Run acceptance scenarios** reports 29/29 passing.

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer for the Maven commands below

## Build and run

Run all commands from the project root, where `rooms.txt` is located:

```powershell
mvn clean compile
mvn test
mvn compile exec:java
```

On Windows, `run.bat` can compile and start the console without Maven:

```powershell
.\run.bat
```

Enter the number of a menu entry to open it, or `0` to exit. In the acceptance-scenarios menu, option `4` runs all scenarios.

## What the system covers

| Role | Actions |
| --- | --- |
| Receptionist | Create and pay for bookings, check guests in and out, cancel, mark no-shows, undo and redo supported actions |
| Housekeeping | List cleaning tasks and mark rooms clean |
| Manager | Switch pricing and payment providers, export monthly occupancy and revenue reports, set the demonstration date |

The acceptance screen runs 29 acceptance and regression scenarios and prints each expected result beside the actual result. The suite includes Appendix A scenarios and checks for past dates, undo behavior, overlapping bookings, and cancellation undo conflicts. A `PENDING` booking reserves its dates as soon as it is created; only confirmed, checked-in and checked-out bookings count toward occupancy. Room availability is checked before creation, payment, and undoing a cancellation, so no room is ever double-booked.

## Configuration

Rooms are listed in `rooms.txt`, one per line: `TYPE;NUMBER[;STATUS]`.

- `TYPE`: `SINGLE`, `DOUBLE` or `SUITE`
- `STATUS`: `AVAILABLE` (default), `OCCUPIED`, `DIRTY` or `MAINTENANCE`
- Lines starting with `#` are comments.

The default payment provider is `PAYFAST`. Set `HOTELHUB_PAYMENT_PROVIDER` to `GLOBALPAY` to choose the other provider by configuration.

## Design patterns

| Feature | Pattern | Package |
| --- | --- | --- |
| Room creation | Factory Method | `hotelhub.room.factory` |
| Booking creation | Builder | `hotelhub.booking` |
| Pricing and refunds | Strategy | `hotelhub.pricing`, `hotelhub.refund` |
| Optional extras | Decorator | `hotelhub.pricing.extras` |
| Payment providers | Adapter | `hotelhub.payment` |
| Booking lifecycle | State | `hotelhub.booking.state` |
| Notifications | Observer | `hotelhub.notification` |
| Receptionist actions | Command | `hotelhub.command` |

## Project layout

```text
src/main/java/hotelhub/        application code; Main is the composition root
src/main/java/com/thirdparty/  provided payment SDK stubs
src/test/java/                 unit tests
docs/diagrams/                 PlantUML class diagrams
rooms.txt                      room configuration
```

## Contributing

Work on a feature branch and merge through a pull request reviewed by the other team member.
