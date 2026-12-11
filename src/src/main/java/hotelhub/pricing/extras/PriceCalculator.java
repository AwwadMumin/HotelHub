package hotelhub.pricing.extras;

import hotelhub.model.Money;

/** Decorator component: room charges plus extras. */
public interface PriceCalculator {
    Money calculate();
}
