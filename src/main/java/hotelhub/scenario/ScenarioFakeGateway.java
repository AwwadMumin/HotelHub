package hotelhub.scenario;

import hotelhub.model.Money;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentResult;
import java.math.BigDecimal;

/** Deterministic provider double used by acceptance scenarios. */
public final class ScenarioFakeGateway implements PaymentGateway {
    private final String provider;
    private final BigDecimal limit;

    public ScenarioFakeGateway(String provider, BigDecimal limit) {
        this.provider = provider;
        this.limit = limit;
    }

    @Override public PaymentResult charge(Money amount, String reference) {
        if (amount.amount().compareTo(limit) > 0) {
            return PaymentResult.declined("Over provider limit");
        }
        return PaymentResult.success(new PaymentReceipt(provider, provider + "-" + reference));
    }

    @Override public PaymentResult refund(PaymentReceipt receipt, Money amount) {
        return PaymentResult.success(receipt);
    }
}
