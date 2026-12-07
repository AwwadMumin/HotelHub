# HotelHub

A rebuild of the Nablus Grand Hotel booking system in object-oriented Java.
Final project for Advanced Software Engineering, An-Najah National University.

> **Status:** in development. The build, the shared contracts and the value objects are in place.
> The features below are not implemented yet unless the code says otherwise.

## Requirements
- JDK 17 or newer
- Maven 3.9 or newer

## Build and run
Run all commands from the project root, where `rooms.txt` is.

```bash
mvn clean compile        # build
mvn test                 # run the unit tests
mvn compile exec:java    # start the console application
```

Enter the number of a menu entry to open it, or `0` to exit.

## What the system covers
The console application has three roles:

| Role | Actions |
|---|---|
| Receptionist | Create, pay, check in, check out, cancel, mark no-show, undo and redo |
| Housekeeping | List tasks, mark rooms as cleaned |
| Manager | Switch pricing policy and payment provider, monthly occupancy and revenue report |

A **Run acceptance scenarios** menu option will run the scenarios of Appendix A of the project
description and print each actual result next to the expected one.

## Configuration
Rooms are listed in `rooms.txt`, one per line: `TYPE;NUMBER[;STATUS]`.

- `TYPE`: `SINGLE`, `DOUBLE` or `SUITE`
- `STATUS`: `AVAILABLE` (default), `OCCUPIED`, `DIRTY` or `MAINTENANCE`
- Lines starting with `#` are comments.

## Design patterns
| Feature | Pattern | Package |
|---|---|---|
| Room creation | Factory Method | `hotelhub.room.factory` |
| Booking creation | Builder | `hotelhub.booking` |
| Pricing and refund policies | Strategy | `hotelhub.pricing`, `hotelhub.refund` |
| Extras | Decorator | `hotelhub.pricing.extras` |
| Payment providers | Adapter | `hotelhub.payment` |
| Booking lifecycle | State | `hotelhub.booking.state` |
| Notifications | Observer | `hotelhub.notification` |
| Receptionist actions | Command | `hotelhub.command` |

## Project layout
```
src/main/java/hotelhub/        application code; Main is the composition root
src/main/java/com/thirdparty/  provided payment SDKs (do not modify)
src/test/java/                 unit tests
docs/diagrams/                 PlantUML class diagrams
rooms.txt                      room configuration
```

## Contributing
Work on a feature branch and merge through a pull request reviewed by the other team member.
