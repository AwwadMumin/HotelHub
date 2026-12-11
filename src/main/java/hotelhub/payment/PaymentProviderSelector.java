package hotelhub.payment;

/** Port for selecting the active configured payment provider. */
public interface PaymentProviderSelector {
    void setProvider(String provider);
}
