package trading;
import prices.Price;
import prices.InvalidPriceException;
import prices.PriceFactory;
import user.InvalidUserException;
import market.CurrentMarketTracker;

public class ProductBook {

    private final String product;
    private final ProductBookSide buySide;
    private final ProductBookSide sellSide;

    public ProductBook(String product) throws InvalidBookException {
        if (product == null || !product.matches("^[A-Za-z0-9.]{1,5}$")) {
            throw new InvalidBookException("Product must be 1-5 numbers/letters long (i.e., WMT, F, 3M, GOOGL, WOOF, AKO.A, etc.)");
        }

        this.product = product.toUpperCase();
        this.buySide = new ProductBookSide(BookSide.BUY);
        this.sellSide = new ProductBookSide(BookSide.SELL);
    }

    //adds a tradable
    public TradableDTO add(Tradable t) throws InvalidTradableException, InvalidPriceException, InvalidUserException {
        if (t == null) throw new InvalidTradableException("Tradable cannot be null");
        TradableDTO dto;    //variable initiation
        if (t.getSide() == BookSide.BUY) {  //if tradable is in BUY side...
            dto = buySide.add(t);   //add the tradable information to the dto
        } else {    //if tradable is in SELL side...
            dto = sellSide.add(t);  //add this tradable's information the dto instead
        }
        tryTrade(); //try to do the trade
        updateMarket(); //update market
        return dto; //return the dto containing the information
    }

    //adds the DTOs from both sides to an array
    public TradableDTO[] add(Quote qte) throws InvalidQuoteException, InvalidBookException,
            InvalidPriceException, InvalidTradableException, InvalidUserException {
        if (qte == null) throw new InvalidQuoteException("Quote cannot be null");
        removeQuotesForUser(qte.getUser()); //get the user
        TradableDTO buyDTO = buySide.add(qte.getQuoteSide(BookSide.BUY));   //add the BUY side quote to the buyDTO
        TradableDTO sellDTO = sellSide.add(qte.getQuoteSide(BookSide.SELL)); //add the SELL side quote to the sellDTO
        tryTrade(); //try to do the trade
        return new TradableDTO[]{buyDTO, sellDTO};  //return both DTOs in an array list
    }

    //cancel method for orders
    public TradableDTO cancel(BookSide side, String orderId) throws InvalidOrderException, InvalidTradableException,
            InvalidUserException, InvalidPriceException {
        if (orderId == null) throw new InvalidOrderException("Order Id cannot be null");
        TradableDTO dto;
        if (side ==  BookSide.BUY) {    //if BUY side...
            dto = buySide.cancel(orderId); //cancel order
        } else if (side == BookSide.SELL) { //if SELL side
            dto = sellSide.cancel(orderId);    //cancel this order instead
        } else {
            throw new InvalidOrderException("Order must be BUY or SELL.");
        }
        updateMarket(); //update market
        return dto;
    }

    //adds the DTOs from both sides to an array (method used for quotes)
    public TradableDTO[] removeQuotesForUser(String userName) throws InvalidQuoteException, InvalidTradableException,
            InvalidUserException, InvalidPriceException {
        if (userName == null) throw new InvalidQuoteException("User namer cannot be null");
        TradableDTO buyDTO = buySide.removeQuotesForUser(userName);     //remove quote from the BUY side
        TradableDTO sellDTO = sellSide.removeQuotesForUser(userName);   //remove qoute from the SELL side
        updateMarket(); //update market
        return new TradableDTO[]{buyDTO, sellDTO};  //return both DTOs in an array list
    }

    //checks if the book sides are tradable, and if so, performs the  trades
    public void tryTrade() throws InvalidPriceException, InvalidTradableException, InvalidUserException {
        Price buyTopPrice = buySide.topOfBookPrice();   //get the top price (key) for the BUY book side
        Price sellTopPrice = sellSide.topOfBookPrice(); //get the top price (key) for the SELL book side
        if (buyTopPrice == null || sellTopPrice == null) return;    //if any is null, return

        int buyTopVol = buySide.topOfBookVolume();      //get the volume (value) from the price at the top of the BUY book side
        int sellTopVol = sellSide.topOfBookVolume();    //get the volume (value) from the price at the top of the SELL book side
        int totalToTrade = Math.max(buyTopVol, sellTopVol); //calculate the totalToTrade int
        while (totalToTrade > 0) {  //as long as totalToTrade is greater than 0 (loop)...
            buyTopPrice = buySide.topOfBookPrice();     //update the top price (key) for the BUY book side
            sellTopPrice = sellSide.topOfBookPrice();   //update the top price (key) for the SELL book side
            if (buyTopPrice != null && sellTopPrice != null && buyTopPrice.greaterOrEqual(sellTopPrice)) {  //if neither top price is null, nor buy price is greater or equal than sell price...
                buyTopVol = buySide.topOfBookVolume();      //update the volume (value) from the price at the top of the BUY book side
                sellTopVol = sellSide.topOfBookVolume();    //update the volume (value) from the price at the top of the SELL book side
                int toTrade = Math.min(buyTopVol, sellTopVol);  //calculate the volume to trade
                buySide.tradeOut(buyTopPrice, toTrade);     //trade out the calculated volume for the top price on the BUY book
                sellSide.tradeOut(sellTopPrice, toTrade);   //trade out the calculated volume for the top price on the SELL book
                totalToTrade -= toTrade;    //update the totalToTrade value
            } else return;  //if any of the clauses above fails, return
        }
    }

    //get the summary of what is in the top of the book
    public String getTopOfBookString(BookSide side) throws InvalidBookException {
        if  (side == BookSide.BUY) {    //if it is in the BUY side...
            if (buySide.topOfBookPrice() == null) { //if the top price is null
                return "Top of BUY book: " + PriceFactory.makePrice(0).toString() + " x " + buySide.topOfBookVolume();  //return a price object 0 (created with the price factory)
            } else {    //if not null
                return "Top of BUY book: " + buySide.topOfBookPrice() + " x " + buySide.topOfBookVolume();  //return the top price and volume
            }
        } else if  (side == BookSide.SELL) {    //if it is in the SELL side
            if (sellSide.topOfBookPrice() == null) {    //if the top price is null
                return "Top of SELL book: " + PriceFactory.makePrice(0).toString() + " x " + sellSide.topOfBookVolume();    //return a price object 0 (created with the price factory)
            } else {    //if not null
                return "Top of SELL book: " + sellSide.topOfBookPrice() + " x " + sellSide.topOfBookVolume();   //return the top price and volume
            }
        } else {
            throw new InvalidBookException("Book must be BUY or SELL.");
        }
    }

    //report the current market values
    private void updateMarket() throws InvalidPriceException {
        Price buyTopPrice = buySide.topOfBookPrice();   //get the top price (key) for the BUY book side
        int buyTopVol = buySide.topOfBookVolume();      //get the volume (value) from the price at the top of the BUY book side

        Price sellTopPrice = sellSide.topOfBookPrice(); //get the top price (key) for the SELL book side
        int sellTopVol = sellSide.topOfBookVolume();    //get the volume (value) from the price at the top of the SELL book side

        CurrentMarketTracker.getInstance().updateMarket(product, buyTopPrice, buyTopVol, sellTopPrice, sellTopVol); //update current market values
    }

    //customize the toString method
    @Override
    public String toString() {
        return "Product Book: " + product + "\n" +
                buySide.toString() + "\n" +
                sellSide.toString();
    }
}