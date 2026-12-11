package hotelhub.model.room;

import hotelhub.model.Money;

/** Published room rates used to build room charges. */
public final class RoomRates {
    private RoomRates() { }
    public static final Money SINGLE_PER_NIGHT = Money.of("50");
    public static final Money DOUBLE_PER_NIGHT = Money.of("80");
    public static final Money DOUBLE_BREAKFAST_PER_NIGHT = Money.of("10");
    public static final Money SUITE_PER_NIGHT = Money.of("150");
    public static final Money SUITE_BUTLER_SERVICE = Money.of("30");
    public static final Money SUITE_WELCOME_BASKET = Money.of("25");
}
