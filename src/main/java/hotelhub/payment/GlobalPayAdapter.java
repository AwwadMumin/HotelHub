package hotelhub.payment;
import com.thirdparty.GlobalPayGateway;
import hotelhub.model.Money;
public final class GlobalPayAdapter implements PaymentGateway {
    private final GlobalPayGateway gateway; private final String token;
    public GlobalPayAdapter(GlobalPayGateway gateway,String token) { this.gateway=gateway; this.token=token; }
    @Override public PaymentResult charge(Money amount,String reference) {
        try {
            return PaymentResult.success(new PaymentReceipt("GLOBALPAY",
                    gateway.charge(token, amount.amount(), PaymentConstants.CURRENCY_ISO_CODE, reference)));
        } catch (GlobalPayGateway.GlobalPayException exception) {
            return PaymentResult.declined("GlobalPay declined the payment (" + exception.getMessage() + ")");
        }
    }
    @Override public PaymentResult refund(PaymentReceipt receipt,Money amount) {
        try {
            gateway.refund(token, receipt.transactionId(), amount.amount());
            return PaymentResult.success(receipt);
        } catch (GlobalPayGateway.GlobalPayException exception) {
            return PaymentResult.declined("GlobalPay rejected the refund (" + exception.getMessage() + ")");
        }
    }
}
