# Pattern justification: State, Builder, Command

## State
**Problem.** What a receptionist may do depends on where the booking is in its lifecycle.

```plantuml
@startuml
class Booking <<Context>>
interface BookingState <<State>>
class PendingState <<ConcreteState>>
class ConfirmedState <<ConcreteState>>
class CheckedInState <<ConcreteState>>
class CheckedOutState <<ConcreteState>>
class CancelledState <<ConcreteState>>
class NoShowState <<ConcreteState>>
Booking o-> "1" BookingState
BookingState <|.. AbstractBookingState
AbstractBookingState <|-- PendingState
AbstractBookingState <|-- ConfirmedState
AbstractBookingState <|-- CheckedInState
AbstractBookingState <|-- CheckedOutState
AbstractBookingState <|-- CancelledState
AbstractBookingState <|-- NoShowState
@enduml
```

**Without it.** `pay`, `checkIn`, `checkOut`, `cancel` and `markNoShow` would each test the status
in an if chain, and a new status would mean editing all five.

**Trade-offs.** More classes, and the transition table is spread across them. Undo must move
backwards, which no state allows, so commands save the previous state and restore it with
`transitionTo`. That method is public and relies on callers to use it only for this.

## Builder
**Problem.** A booking has required fields, several optional extras and date rules.

```plantuml
@startuml
class BookingBuilder <<Builder>>
class Booking <<Product>>
class ReceptionistMenu <<Director>>
ReceptionistMenu ..> BookingBuilder
BookingBuilder ..> Booking : creates
@enduml
```

**Without it.** Long or overloaded constructors, with validation and pricing repeated by each caller.

**Trade-offs.** Missing fields are detected at run time, not by the compiler. One builder makes one booking.

## Command
**Problem.** Receptionists make mistakes and need multi-level undo and redo, with an audit trail.

```plantuml
@startuml
interface Command <<Command>>
class CommandHistory <<Invoker>>
class BookingService <<Receiver>>
class ReceptionistMenu <<Client>>
CommandHistory o-> "0..*" Command
Command <|.. CreateBookingCommand
Command <|.. CheckInCommand
Command <|.. CheckOutCommand
Command <|.. CancelBookingCommand
CreateBookingCommand --> BookingService
CheckInCommand --> BookingService
CheckOutCommand --> BookingService
CancelBookingCommand --> BookingService
ReceptionistMenu --> CommandHistory
@enduml
```

**Without it.** The menu would have to remember what it last did and how to reverse each action.

**Trade-offs.** One class per action, and each must save what it changes. Payment and no-show are
not commands, so they cannot be undone. A command whose undo is refused is dropped from the
history so that it does not block earlier ones. Undoing sends the guest a notification of the
restored state.
