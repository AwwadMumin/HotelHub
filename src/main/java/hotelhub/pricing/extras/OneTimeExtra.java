package hotelhub.pricing.extras;
import hotelhub.model.Money;
public class OneTimeExtra extends PriceDecorator {
    private final Money amount;
    public OneTimeExtra(PriceCalculator base, Money amount) { super(base); this.amount=amount; }
    @Override public Money calculate() { return base.calculate().plus(amount); }
}
