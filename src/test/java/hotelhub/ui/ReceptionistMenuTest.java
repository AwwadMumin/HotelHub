package hotelhub.ui;

import hotelhub.command.CommandHistory;
import hotelhub.repository.InMemoryGuestRepository;
import hotelhub.repository.InMemoryRoomRepository;
import hotelhub.support.Fixture;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceptionistMenuTest {
    @Test
    void createsPaysAndCancelsThroughTheMenuAndReportsErrors() {
        Fixture f = new Fixture(LocalDate.of(2027, 3, 1));
        InMemoryRoomRepository rooms = new InMemoryRoomRepository();
        rooms.save(f.room);
        String input = String.join("\n",
                "3", "Ahmad", "ahmad.mail.com",
                "3", "Ahmad", "ahmad@mail.com", "", "regular",
                "4", "ahmad@mail.com", "201", "2027-03-10", "2027-03-13", "n", "n", "n", "",
                "6", "b1",
                "5", "b1",
                "8", "b1",
                "10", "0") + "\n";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ReceptionistMenu(new Scanner(input), new PrintStream(bytes), f.service,
                new CommandHistory(entry -> { }), f.bookings, rooms, new InMemoryGuestRepository(),
                f::builder, id -> { }).open();
        String output = bytes.toString();
        for (String expected : new String[]{"Invalid email", "Created B1, total 174.00",
                "cannot check in a PENDING booking", "Payment succeeded", "Refund: 174.00", "Cannot undo"}) {
            assertTrue(output.contains(expected), expected + " missing from:\n" + output);
        }
    }
}
