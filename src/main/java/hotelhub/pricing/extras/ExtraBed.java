package hotelhub.pricing.extras;
import hotelhub.pricing.PricingRates;
public final class ExtraBed extends PriceDecorator {
    private final int nights;
    public ExtraBed(PriceCalculator base, int nights) { super(base); this.nights=nights; }
    @Override public hotelhub.model.Money calculate() { return base.calculate().plus(PricingRates.EXTRA_BED_PER_NIGHT.times(nights)); }
}
