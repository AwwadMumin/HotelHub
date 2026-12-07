package hotelhub.ui;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

public class MainMenu {
    private final List<Menu> menus;
    private final Scanner in;
    private final PrintStream out;

    public MainMenu(List<Menu> menus, Scanner in, PrintStream out) {
        this.menus = List.copyOf(menus);
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.println("\n=== HotelHub ===");
            for (int i = 0; i < menus.size(); i++) {
                out.println((i + 1) + ") " + menus.get(i).title());
            }
            out.println("0) Exit");
            out.print("> ");
            if (!in.hasNextLine()) {
                return;
            }
            String choice = in.nextLine().trim();
            if (choice.equals("0")) {
                return;
            }
            open(choice);
        }
    }

    private void open(String choice) {
        for (int i = 0; i < menus.size(); i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                menus.get(i).open();
                return;
            }
        }
        out.println("Invalid choice");
    }
}
