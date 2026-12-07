package hotelhub.payment;

import hotelhub.model.Money;

/** Never lets an SDK exception or error code escape. */
public interface PaymentGateway {
    PaymentResult charge(Money amount, String reference);

    PaymentResult refund(PaymentReceipt original, Money amount);
}
