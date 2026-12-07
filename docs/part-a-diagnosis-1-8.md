# Part A: legacy diagnosis, problems 1-8

| # | File / method | Problem | Principle or smell | Consequence |
|---|---|---|---|---|
| 1 | `HotelManager` (whole class) | Holds rooms, pricing, persistence, email, receipts, refunds and reports | SRP; God class | Any change to one concern risks the others; nothing can be tested alone |
| 2 | `HotelManager.bookRoom` | `switch (roomType)` decides the price | OCP | A new room type means editing the booking method |
| 3 | `MaintenanceRoom.getPrice/setPrice` | A subclass that throws where `Room` promises a value | LSP | Callers must test `instanceof MaintenanceRoom` or crash |
| 4 | `HotelService` | One interface for booking, cancelling, cleaning, reporting and marketing | ISP; fat interface | Every implementer must provide methods it does not need |
| 5 | `HotelManager` fields | Creates `MySqlDatabase` and `EmailSender` with `new` | DIP; hidden dependencies | The database or mail system cannot be replaced or faked |
| 6 | `HousekeepingStaff` | Throws `UnsupportedOperationException` for booking methods and leaves others empty | LSP, ISP; refused bequest | A `HotelService` reference may fail or silently do nothing |
| 7 | `HotelManager.bookings` | A booking is the string `"name,email,room,nights,total"` | Primitive obsession | Fields are read by position; a comma in a name corrupts the record |
| 8 | `Room.price`, `bookRoom`, `cancelBooking` | Money is a `double` | Primitive obsession | Rounding errors in totals and refunds |

## Snippet for problem 2: switch on room type

Legacy:
```java
switch (roomType) {
    case "SINGLE": break;
    case "DOUBLE": total = total + 10 * nights; break;
    case "SUITE":  total = total + 30 * nights; total = total + 25; break;
    default:       System.out.println("ERROR: unknown room type"); return -1;
}
```

New design: every room type computes its own charges, so no caller asks which type it has.
```java
public abstract class Room {
    public abstract Money charges(int nights);
}
```
Adding a type means adding a subclass and its factory; booking code does not change.

## Snippet for problem 5: dependencies created inside the class

Legacy:
```java
private MySqlDatabase db = new MySqlDatabase();
private EmailSender email = new EmailSender();
```

New design: the service depends on interfaces and receives them; only `Main` chooses implementations.
```java
public BookingService(BookingRepository bookings, PaymentGateway payments,
                      Map<MembershipLevel, RefundPolicy> refundPolicies,
                      BookingEventPublisher events, Clock clock) { ... }
```
The unit tests use this to run the whole booking flow with fake payment and events and a fixed date.
