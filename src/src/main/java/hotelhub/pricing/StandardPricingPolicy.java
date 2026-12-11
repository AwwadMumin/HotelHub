package hotelhub.pricing;
import hotelhub.model.Money;
public final class StandardPricingPolicy implements PricingPolicy {
    @Override public Money apply(Money subtotal, PricingContext c) {
        Money v = subtotal;
        int month = c.checkIn().getMonthValue();
        if (month >= PricingRates.SUMMER_START_MONTH && month <= PricingRates.SUMMER_END_MONTH) {
            v = v.times(PricingRates.SUMMER_SURCHARGE);
        }
        if (c.nights() >= PricingRates.LONG_STAY_MINIMUM_NIGHTS) {
            v = v.times(PricingRates.LONG_STAY_DISCOUNT);
        }
        v = v.times(c.level().priceFactor());
        return v;
    }
}
