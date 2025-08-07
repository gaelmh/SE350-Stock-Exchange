package trading;
import prices.Price;
import prices.InvalidPriceException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.TreeMap;

import user.InvalidUserException;
import user.UserManager;

public class ProductBookSide {

    private final BookSide side;
    final TreeMap<Price, ArrayList<Tradable>> bookEntries;

    public ProductBookSide(BookSide side) throws InvalidBookException {
        if (side == null) throw new InvalidBookException("Side must be BUY or SELL.");
        this.side = side;
        if (side == BookSide.BUY) {
            this.bookEntries = new TreeMap<>(Collections.reverseOrder());
        } else {
            this.bookEntries = new TreeMap<>();
        }
    }

    //add the incoming tradable to the TreeMap
    public TradableDTO add(Tradable o) throws InvalidTradableException, InvalidUserException {
        if (o == null) throw new InvalidTradableException("Tradable cannot be null.");
        bookEntries.putIfAbsent(o.getPrice(), new ArrayList<>()); // if the key  is not in the TreeMap, add it
        bookEntries.get(o.getPrice()).add(o);  // add the tradable associated to the price to the TreeMap
        TradableDTO dto = new TradableDTO(o); //create TradableDTO with o's information
        UserManager.getInstance().updateTradable(o.getUser(), dto); //update user's tradable
        return dto;  //return dto
    }

    //cancel a tradable from the book
    public TradableDTO cancel(String tradableId) throws InvalidTradableException, InvalidUserException {
        for (Price price : bookEntries.keySet()) {  //for each price in the TreeMap...
            ArrayList<Tradable> tradables = bookEntries.get(price); //get the list of tradables
            for (int i = 0; i < tradables.size(); i++) {    //for each tradable current price...
                Tradable t = tradables.get(i);  //get the object
                if (t.getId().equals(tradableId)) { //if the current's tradable id is equal to the id passed in...
//                    System.out.println("**CANCEL: " + t);   //print cancel statement with tradable's information
                    t.setCancelledVolume(t.getRemainingVolume());   //set the cancelled volume to the remaining volume
                    t.setRemainingVolume(0);    //set the remaining volume to 0
                    tradables.remove(i);    //remove the tradable
                    if (tradables.isEmpty()) {  //if there are no more tradables...
                        bookEntries.remove(price);  //remove the price (key)
                    }
                    TradableDTO dto = new TradableDTO(t); //create TradableDTO with t's information
                    UserManager.getInstance().updateTradable(t.getUser(), dto); //update user's tradable
                    return dto;  //return dto
                }
            }
        }
        return null;
    }

    //return a DTO made from a cancelled quote
    public TradableDTO removeQuotesForUser(String userName) throws InvalidTradableException, InvalidUserException {
        for (Price price : bookEntries.keySet()) {  //for each price in the TreeMap...
            ArrayList<Tradable> tradables = bookEntries.get(price); //get the list of tradables
            for (int i = 0; i < tradables.size(); i++) {    //for each tradable at current price...
                Tradable t = tradables.get(i);  //get the object
                if (t.getUser().equals(userName)) { //if the tradable's user is equal to the user passed in...
                    TradableDTO cancelledTradable = cancel(t.getId());  //cancel the tradable and assign it to a DTO
                    if (tradables.isEmpty()) {  //if there are no more tradables...
                        bookEntries.remove(price);  //remove the price (key)
                    }
                    UserManager.getInstance().updateTradable(t.getUser(), cancelledTradable); //update user's tradable
                    return cancelledTradable;   //return the DTO with the cancelled tradable
                }
            }
        }
        return null;
    }

    //return the first key of the TreeMap
    public Price topOfBookPrice() {
        if (bookEntries.isEmpty()) {    //if the TreeMap is empty;
            return null;    //return null
        } else {        //if not empty
            return bookEntries.firstKey();  //get the first price (key)
        }
    }

    //return the top volume (given the order of the TreeMaps, in both cases is the first entry)
    public int topOfBookVolume() {
        if (bookEntries.isEmpty()) return 0;
        int totalVolume = 0;
        for (Tradable t : bookEntries.firstEntry().getValue()) {    //for each tradable on the top price of the book
            totalVolume += t.getRemainingVolume();  //add the remaining volume to the total volume
        }
        return totalVolume; //return the total volume
    }

    //trade any tradables at the price or better than the price passed in, up to the volume passed in
    public void tradeOut(Price price, int vol) throws InvalidPriceException, InvalidTradableException, InvalidUserException {
        Price topPrice = topOfBookPrice();  //get the top price of the book
        if (topPrice == null || topPrice.greaterThan(price)) return;    //if null or greater than the price passed in, return
        ArrayList<Tradable> atPrice = bookEntries.get(topPrice);    //get the tradables at the top price (array list)
        int totalVolAtPrice = 0;
        for (Tradable t : atPrice) {    //for each tradable...
            totalVolAtPrice += t.getRemainingVolume();  //add the remaining volume to the total volume at price
        }
        if (vol >= totalVolAtPrice) {   //if the volume passed in is greater or equal than the total volume at price...
            for (Tradable t : atPrice) {    //for each tradable...
                int rv = t.getRemainingVolume();    //set the remaining volume to a variable rv
                t.setFilledVolume(t.getOriginalVolume());   //set the filled volume to the original volume value
                t.setRemainingVolume(0);    //set the remaining volume to 0
                System.out.println("\tFULL FILL: (" + t.getSide() + " " + rv + ") " + t);   //print FULL FILL statement
                UserManager.getInstance().updateTradable(t.getUser(), new TradableDTO(t)); //update user's tradable
            }
            bookEntries.remove(topPrice);   //remove the price (key)
        } else {    //if the volume passed in is not greater or equal than the total volume at price...
            int remainder = vol;    //set the remainder to the volume passed in
            for (Tradable t : atPrice) {    //for each tradable...
                if (remainder <= 0) return; //if the remainder is less than or equal to 0, return
                double ratio = (double) t.getRemainingVolume() / totalVolAtPrice;   //set the ratio equal to the remaining volume divided by the total volume at price
                int toTrade = (int) Math.ceil(vol * ratio); //set volume to trade to the ceiling of the volume passed in times the ratio
                toTrade = Math.min(toTrade, remainder); //set volume to trade to the lowest value between the volume to trade and the remainder
                t.setFilledVolume(t.getFilledVolume()+toTrade); //set the filled volume to the filled volume plus the volume to trade
                t.setRemainingVolume(t.getRemainingVolume()-toTrade);   //set the remaining volume to the remaining volume minus the volume to trade
                System.out.println("\tPARTIAL FILL: (" + t.getSide() + " " + toTrade + ") " + t);   //print PARTIAL FILL statement
                remainder -= toTrade;   //subtract the volume to trade from the remainder
                UserManager.getInstance().updateTradable(t.getUser(), new TradableDTO(t)); //update user's tradable
            }
        }
    }

    //customize the toString method
    @Override
    public String toString() {
        if (bookEntries.isEmpty()) return "Side: " + side + "\n\t<Empty>";

        StringBuilder result = new StringBuilder("Side: " + side + "\n");
        for (Price price : bookEntries.keySet()) {
            result.append("\t").append(price).append(":").append("\n");
            for (Tradable t : bookEntries.get(price)) {
                result.append("\t\t\t").append(t.toString()).append("\n");
            }
        }
        return result.toString();
    }
}
