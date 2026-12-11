package hotelhub.pricing;

import hotelhub.model.Money;

/** Strategy: adjusts a subtotal. VAT and rounding are applied afterwards, not here. */
public interface PricingPolicy {
    Money apply(Money subtotal, PricingContext context);
}
