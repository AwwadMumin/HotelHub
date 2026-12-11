# HotelHub

A console-based rebuild of the Nablus Grand Hotel booking system in object-oriented Java. Final project for Advanced Software Engineering, An-Najah National University.

> **Implementation status:** The core console application is implemented. With JDK 17, the source compiles, all 11 JUnit tests pass, and the menu reports 28/28 acceptance and regression scenarios passing. The final course report still needs the actual change request and verified team contribution details.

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

The acceptance screen runs 28 acceptance and regression scenarios and prints each expected result beside the actual result. The suite includes Appendix A scenarios and checks for past dates, undo behavior, and overlapping pending bookings. Unpaid `PENDING` bookings do not block dates or count toward occupancy. Room availability is checked again before payment so overlapping bookings cannot both be confirmed.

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
