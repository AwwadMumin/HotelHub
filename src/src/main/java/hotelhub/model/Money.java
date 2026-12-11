package hotelhub.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Immutable amount of money. Multiplication keeps full precision;
 * call {@link #round()} once, at the end of a calculation.
 */
public final class Money {
    public static final Money ZERO = Money.of("0");

    private final BigDecimal amount;

    private Money(BigDecimal amount) {
        this.amount = amount;
    }

    public static Money of(String amount) {
        return new Money(new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP));
    }

    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public Money times(BigDecimal factor) {
        return new Money(amount.multiply(Objects.requireNonNull(factor)));
    }

    public Money times(int factor) {
        return times(BigDecimal.valueOf(factor));
    }

    public Money round() {
        return new Money(amount.setScale(2, RoundingMode.HALF_UP));
    }

    public BigDecimal amount() {
        return amount;
    }

    @Override
    public boolean equals(Object o) {
        return o == this || (o != null && o.getClass() == Money.class && amount.compareTo(((Money) o).amount) == 0);
    }

    @Override
    public int hashCode() {
        return amount.stripTrailingZeros().hashCode();
    }

    @Override
    public String toString() {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
