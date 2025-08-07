package user;
import prices.Price;
import prices.PriceFactory;
import trading.TradableDTO;
import java.util.HashMap;
import market.CurrentMarketObserver;
import market.CurrentMarketSide;

public class User implements CurrentMarketObserver {

    private final String userId;
    private final HashMap<String, TradableDTO> tradables;
    private final HashMap<String, CurrentMarketSide[]> currentMarkets = new HashMap<>();

    public User(String userId) throws InvalidUserException {
        this.userId = validateUserId(userId);
        this.tradables = new HashMap<>();
    }

    //ensures the incoming value meets the user format
    private String validateUserId(String userId) throws InvalidUserException {
        if (userId == null || !userId.matches("^[A-Z]{3}$")) {
            throw new InvalidUserException("User must be a 3-letter code (i.e. XRF, BBT, KNT, etc.)");
        } else {
            return userId.toUpperCase();
        }
    }

    //get the User Id
    public String getUserId() {
        return userId;
    }

    //adds the incoming tradable to a hash map
    public void updateTradable(TradableDTO o) {
        if (o != null){ //if the incoming tradable is not null
            tradables.put(o.tradableId(), o);   //put the tradable in the hash map
        }
    }

    //updates the current market
    @Override
    public void updateCurrentMarket(String symbol, CurrentMarketSide buySide, CurrentMarketSide sellSide) {
        if (symbol != null) {   //if the symbol is not null
            CurrentMarketSide[] sides = new CurrentMarketSide[2];   //create a new 2-element array with the CurrentMarketSide information
            sides[0] = buySide;     //get the BUY book side
            sides[1] = sellSide;    //get the SELL book side
            currentMarkets.put(symbol, sides);  //put the information in the hash map
        }
    }

    //get the current market
    public String getCurrentMarkets() {
        StringBuilder sb = new StringBuilder(); //new string
        if (!currentMarkets.isEmpty()) {    //if the current market hash map is not empty
            for (String symbol : currentMarkets.keySet()) { //for every symbol...
                CurrentMarketSide[] sides = currentMarkets.get(symbol); //get the symbol
                CurrentMarketSide buySide = sides[0];   //get the BUY book side information
                CurrentMarketSide sellSide = sides[1];  //get the SELL book side information

                sb.append(symbol).append(" ");  //add an empty space to the string

                // Add buy side information
                if (buySide != null) {  //if BUY book side is not empty
                    sb.append(buySide.toString());  //append the BUY book side information
                } else {    //if it is empty
                    sb.append(PriceFactory.makePrice(0));   //make a price with value 0
                }

                sb.append(" - "); // add a "-" to the string

                // Add sell side information
                if (sellSide != null) { //if SELL book side is not empty
                    sb.append(sellSide.toString()); //append the SELL book side information
                } else {    //if it is empty
                    sb.append(PriceFactory.makePrice(0));   //make a price with value 0
                }
                sb.append("\n");    //go to the next line
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("User Id: " + userId);
        if (!tradables.isEmpty()) {
            for (TradableDTO dto : tradables.values()) {
                sb.append("\n\t\t")
                        .append(String.format("Product: %s, Price: %s, OriginalVolume: %d, RemainingVolume: %d, " +
                                        "CancelledVolume: %s, FilledVolume: %d, User: %s, Side: %s, Id: %s",
                                dto.product(), dto.price(), dto.originalVolume(), dto.remainingVolume(),
                                dto.cancelledVolume(), dto.filledVolume(), dto.user(), dto.side(), dto.tradableId()));
            }
        }
        return sb.toString();
    }
}

