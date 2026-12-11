package hotelhub.payment;
import com.thirdparty.PayFastClient;
import hotelhub.model.Money;
import hotelhub.exception.PaymentDeclinedException;
public final class PayFastAdapter implements PaymentGateway {
    private final PayFastClient client; private final String key;
    public PayFastAdapter(PayFastClient client,String key) { this.client=client; this.key=key; }
    @Override public PaymentResult charge(Money amount,String reference) {
        long cents = amount.amount().movePointRight(2).longValueExact();
        int code = client.makeTxn(key, cents, PaymentConstants.CURRENCY_ISO_CODE);
        if (code == 0) return PaymentResult.success(new PaymentReceipt("PAYFAST", reference));
        String reason = code == 451 ? "PayFast transaction limit exceeded"
                : "PayFast declined payment (code " + code + ")";
        return PaymentResult.declined(reason);
    }
    @Override public PaymentResult refund(PaymentReceipt receipt,Money amount) {
        int code = client.reverseTxn(key, amount.amount().movePointRight(2).longValueExact());
        return code == 0 ? PaymentResult.success(receipt)
                : PaymentResult.declined("PayFast refund rejected (code " + code + ")");
    }
}
