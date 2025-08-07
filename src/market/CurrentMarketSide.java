package market;
import prices.Price;
import prices.InvalidPriceException;
import trading.InvalidVolumeException;

public class CurrentMarketSide {

    private final Price price;
    private final int volume;

    public CurrentMarketSide(Price price, int volume) throws InvalidPriceException {
        if (price == null) throw new InvalidPriceException("Price cannot be null.");
        if (volume <= 0 || volume >= 9999) throw new InvalidVolumeException("Volumes must be between 1 and 9999.");

        this.price = price;
        this.volume = volume;
    }

    @Override
    public String toString() {
        return price + "x" + volume;
    }
}
