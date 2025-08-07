package market;

import java.util.ArrayList;
import java.util.HashMap;

public class CurrentMarketPublisher {

    private static CurrentMarketPublisher instance;
    private final HashMap<String, ArrayList<CurrentMarketObserver>> filters = new HashMap<>();

    private CurrentMarketPublisher() { }

    public static CurrentMarketPublisher getInstance() {
        if (instance == null)
            instance = new CurrentMarketPublisher();
        return instance;
    }

    //subscribe to some market
    public void subscribeCurrentMarket(String symbol, CurrentMarketObserver cmo) {
        if (symbol != null && cmo != null) {    //if the symbol and the cmo are not null
            ArrayList<CurrentMarketObserver> observers = filters.computeIfAbsent(symbol, k -> new ArrayList<>());   //if the symbol is not in the observers list it adds it
            if (!observers.contains(cmo)) { //if the market observer is not in the observers list
                observers.add(cmo); //it adds the market observer
            }
        }
    }

    //unsubscribe from some market
    public void unSubscribeCurrentMarket(String symbol, CurrentMarketObserver cmo) {
        if (symbol != null && cmo != null) {    //if the symbol and the cmo are not null
            if (filters.containsKey(symbol)) {  //if the hash map contains the key (symbol)
                ArrayList<CurrentMarketObserver> observers = filters.get(symbol);   //retrieves the list of observers
                observers.remove(cmo);  //removes the market observer from the list
            }
        }
    }

    //includes BUY and SELL book side current market values for a book
    public void acceptCurrentMarket(String symbol, CurrentMarketSide buySide, CurrentMarketSide sellSide) {
        if (symbol != null) {   //if the symbol is not null
            if (!filters.containsKey(symbol)) return;   //if the key is not in the array list it does nothing
            ArrayList<CurrentMarketObserver> observers = filters.get(symbol);   //retrieves the list of observers
            for (CurrentMarketObserver observer : observers) {  //for every observer...
                observer.updateCurrentMarket(symbol, buySide, sellSide);    //update the current market
            }
        }
    }
}

