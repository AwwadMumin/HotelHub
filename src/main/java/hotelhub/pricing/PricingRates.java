package hotelhub.pricing;

import hotelhub.model.Money;
import java.math.BigDecimal;

/** Named rates and extras used by pricing policies. */
public final class PricingRates {
    private PricingRates() { }
    public static final int SUMMER_START_MONTH = 7;
    public static final int SUMMER_END_MONTH = 8;
    public static final int LONG_STAY_MINIMUM_NIGHTS = 7;
    public static final BigDecimal SUMMER_SURCHARGE = new BigDecimal("1.20");
    public static final BigDecimal LONG_STAY_DISCOUNT = new BigDecimal("0.90");
    public static final BigDecimal RAMADAN_DISCOUNT = new BigDecimal("0.85");
    public static final BigDecimal VAT_RATE = new BigDecimal("0.16");
    public static final Money EXTRA_BED_PER_NIGHT = Money.of("15");
    public static final Money AIRPORT_PICKUP_FEE = Money.of("20");
    public static final Money LATE_CHECKOUT_FEE = Money.of("25");
}
