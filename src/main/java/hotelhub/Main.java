package hotelhub;

import hotelhub.ui.MainMenu;
import hotelhub.ui.Menu;

import java.util.List;
import java.util.Scanner;

/** Composition root: the only place that creates concrete infrastructure objects. */
public class Main {
    public static void main(String[] args) {
        // Wiring order: clock, repositories, pricing, payment, listeners, services, menus.
        List<Menu> menus = List.of();
        new MainMenu(menus, new Scanner(System.in), System.out).run();
    }
}
