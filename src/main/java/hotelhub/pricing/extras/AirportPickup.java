package hotelhub.pricing.extras;
import hotelhub.pricing.PricingRates;
public final class AirportPickup extends OneTimeExtra {
    public AirportPickup(PriceCalculator base) { super(base, PricingRates.AIRPORT_PICKUP_FEE); }
}
