package hotelhub.pricing.extras;
import hotelhub.model.Money;
public abstract class PriceDecorator implements PriceCalculator {
    protected final PriceCalculator base;
    protected PriceDecorator(PriceCalculator base) { this.base=base; }
    @Override public abstract Money calculate();
}
