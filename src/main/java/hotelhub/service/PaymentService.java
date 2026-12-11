package hotelhub.service;

import hotelhub.model.Booking;
import hotelhub.model.Money;
import hotelhub.payment.PaymentGateway;
import hotelhub.payment.PaymentReceipt;
import hotelhub.payment.PaymentResult;
import hotelhub.exception.UnknownPaymentProviderException;
import java.util.Map;
import java.util.Objects;

/** Owns provider selection and payment/refund gateway calls. */
public final class PaymentService {
    private final Map<String, PaymentGateway> gateways;
    private String provider;
    public PaymentService(Map<String, PaymentGateway> gateways, String initialProvider) {
        this.gateways = Map.copyOf(gateways);
        setProvider(Objects.requireNonNull(initialProvider));
    }
    public void setProvider(String provider) {
        if (!gateways.containsKey(provider)) {
            throw new UnknownPaymentProviderException("Unknown payment provider: " + provider);
        }
        this.provider = provider;
    }
    public PaymentResult pay(Booking booking) {
        Objects.requireNonNull(booking);
        return gateways.get(provider).charge(booking.total(), booking.id());
    }
    public PaymentResult refund(PaymentReceipt receipt, Money amount) {
        return gateways.get(receipt.provider()).refund(receipt, amount);
    }
}
