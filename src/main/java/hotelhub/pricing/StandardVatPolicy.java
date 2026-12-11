package hotelhub.pricing;

import hotelhub.model.Money;
import java.math.BigDecimal;
import java.util.Objects;

public final class StandardVatPolicy implements VatPolicy {
    @Override public Money apply(Money taxableAmount) {
        BigDecimal vatFactor = BigDecimal.ONE.add(PricingRates.VAT_RATE);
        return Objects.requireNonNull(taxableAmount).times(vatFactor).round();
    }
}
