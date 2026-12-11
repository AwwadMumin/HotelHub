package hotelhub.pricing.extras;
import hotelhub.pricing.PricingRates;
public final class LateCheckout extends OneTimeExtra {
    public LateCheckout(PriceCalculator base) { super(base, PricingRates.LATE_CHECKOUT_FEE); }
}
