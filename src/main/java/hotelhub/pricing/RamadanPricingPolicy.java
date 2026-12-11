package hotelhub.pricing;
import hotelhub.model.Money;
public final class RamadanPricingPolicy implements PricingPolicy {
    @Override public Money apply(Money subtotal, PricingContext c) { return subtotal.times(PricingRates.RAMADAN_DISCOUNT); }
}
