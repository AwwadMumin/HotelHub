package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentResult;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentProviderSelector;
import java.util.Objects;

/** Application service for payment operations through the configured gateway. */
public final class PaymentService {
    private final PaymentGateway gateway;
    private final PaymentProviderSelector providerSelector;

    public PaymentService(PaymentGateway gateway, PaymentProviderSelector providerSelector) {
        this.gateway = Objects.requireNonNull(gateway);
        this.providerSelector = Objects.requireNonNull(providerSelector);
    }

    public void setProvider(String provider) {
        providerSelector.setProvider(provider);
    }

    public PaymentResult pay(Booking booking) {
        Objects.requireNonNull(booking);
        return gateway.charge(booking.total(), booking.id());
    }

    public PaymentResult refund(PaymentReceipt receipt, Money amount) {
        return gateway.refund(Objects.requireNonNull(receipt), Objects.requireNonNull(amount));
    }
}
