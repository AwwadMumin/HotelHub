package hotelhub.pricing;

import hotelhub.model.Money;

/** Applies value-added tax after the selected pricing strategy. */
public interface VatPolicy {
    Money apply(Money taxableAmount);
}
