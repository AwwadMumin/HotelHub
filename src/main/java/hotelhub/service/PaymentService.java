package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentResult;
import hotelhub.payment.SwitchablePaymentGateway;
import java.util.Objects;

/** Application service for payment operations through the configured gateway. */
public final class PaymentService {
    private final SwitchablePaymentGateway gateway;

    public PaymentService(SwitchablePaymentGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }

    public void setProvider(String provider) {
        gateway.setProvider(provider);
    }

    public PaymentResult pay(Booking booking) {
        Objects.requireNonNull(booking);
        return gateway.charge(booking.total(), booking.id());
    }

    public PaymentResult refund(PaymentReceipt receipt, Money amount) {
        return gateway.refund(Objects.requireNonNull(receipt), Objects.requireNonNull(amount));
    }
}
