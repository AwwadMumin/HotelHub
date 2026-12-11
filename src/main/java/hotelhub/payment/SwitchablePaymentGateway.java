package hotelhub.payment;

import hotelhub.exception.UnknownPaymentProviderException;
import hotelhub.model.Money;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** Delegates charges to the selected provider and refunds to the original provider. */
public final class SwitchablePaymentGateway implements PaymentGateway, PaymentProviderSelector {
    private final Map<String, PaymentGateway> providers;
    private String activeProvider;

    public SwitchablePaymentGateway(Map<String, PaymentGateway> providers, String initialProvider) {
        this.providers = Map.copyOf(Objects.requireNonNull(providers));
        setProvider(initialProvider);
    }

    public void setProvider(String provider) {
        String selected = Objects.requireNonNull(provider).trim().toUpperCase(Locale.ROOT);
        if (!providers.containsKey(selected)) {
            throw new UnknownPaymentProviderException("Unknown payment provider: " + provider);
        }
        activeProvider = selected;
    }

    public String activeProvider() {
        return activeProvider;
    }

    public Set<String> availableProviders() {
        return providers.keySet();
    }

    @Override
    public PaymentResult charge(Money amount, String reference) {
        return providers.get(activeProvider).charge(amount, reference);
    }

    @Override
    public PaymentResult refund(PaymentReceipt original, Money amount) {
        PaymentGateway originalProvider = providers.get(original.provider());
        if (originalProvider == null) {
            throw new UnknownPaymentProviderException(
                    "Original payment provider is unavailable: " + original.provider());
        }
        return originalProvider.refund(original, amount);
    }
}
