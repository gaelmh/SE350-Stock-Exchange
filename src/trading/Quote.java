package trading;
import prices.InvalidPriceException;
import prices.Price;
import user.InvalidUserException;

public class Quote {

    private final String user;
    private final String product;
    private final QuoteSide buySide;
    private final QuoteSide sellSide;

    public Quote(String symbol, Price buyPrice, int buyVolume, Price sellPrice, int sellVolume, String userName)
            throws InvalidQuoteException, InvalidPriceException, InvalidOrderException, InvalidUserException {
        if (symbol == null || !symbol.matches("^[A-Za-z0-9.]{1,5}$")) {
            throw new InvalidQuoteException("Product must be 1-5 numbers/letters long (i.e., WMT, F, 3M, GOOGL, WOOF, AKO.A, etc.)");
        }
        if (userName == null || !userName.matches("^[A-Z]{3}$")) {
            throw new InvalidUserException("User must be a 3-letter code (i.e. XRF, BBT, KNT, etc.)");
        }
        if (buyPrice.isNegative() || sellPrice.isNegative()){
            throw new InvalidPriceException("Prices cannot be negative.");
        }
        if (buyVolume <= 0 ||buyVolume >= 9999 ||sellVolume <= 0 ||sellVolume >= 9999){
            throw new InvalidVolumeException("Volumes must be between 1 and 9999");
        }

        this.user = userName.toUpperCase();
        this.product = symbol.toUpperCase();
        this.buySide = new QuoteSide(userName, symbol, buyPrice, buyVolume, BookSide.BUY);
        this.sellSide = new QuoteSide(userName, symbol, sellPrice, sellVolume, BookSide.SELL);
    }

    //returns a reference to the specified QuoteSide (BUY or SELL side).
    public QuoteSide getQuoteSide(BookSide sideIn) throws InvalidQuoteException {
        if (sideIn == BookSide.BUY) { //if BUY side...
            return buySide; //return the buy QuoteSide()object
        }
        else if (sideIn == BookSide.SELL) { //if SELL side...
            return sellSide;    //return the sell QuoteSide() object
        }
        else {
            throw new InvalidQuoteException("Invalid BookSide, must be either BUY or SELL.");
        }
    }

    //get the product
    public String getSymbol() {
        return product;
    }

    //get the user
    public String getUser() {
        return user;
    }
}
