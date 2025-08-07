package market;

import prices.InvalidPriceException;
import prices.Price;
import prices.PriceFactory;

public class CurrentMarketTracker {

    private static CurrentMarketTracker instance;

    //Singleton
    private CurrentMarketTracker() { }

    //gets the instance of the Singleton
    public static CurrentMarketTracker getInstance() {
        if (instance == null)
            instance = new CurrentMarketTracker();
        return instance;
    }

    //updates the market information
    public void updateMarket(String symbol, Price buyPrice, int buyVolume, Price sellPrice, int sellVolume) throws InvalidPriceException {
        Price marketWidth;  //variable to calculate the market width
        if (buyPrice != null && sellPrice != null) {    //if the buy and sell prices are not null
            marketWidth = sellPrice.subtract(buyPrice); //subtracts the buy price from the sell price
        } else {    //if either is null
            marketWidth = PriceFactory.makePrice(0);    //sets the market width to 0
        }

        CurrentMarketSide buySide = null;
        if (buyPrice != null && buyVolume > 0) {    //if the buy price is not null and the buy volume is greater than 0
            buySide = new CurrentMarketSide(buyPrice, buyVolume);   //creates a buy side
        } else if (buyPrice == null) {  //if the buy price is null
            buyPrice = PriceFactory.makePrice(0);   //sets the price to 0
        }

        CurrentMarketSide sellSide = null;
        if (sellPrice != null && sellVolume > 0) {  //if the sell price is not null and the sell volume is greater than 0
            sellSide = new CurrentMarketSide(sellPrice, sellVolume);    //creates a sell side
        } else if (sellPrice == null) { //if the sell price is null
            sellPrice = PriceFactory.makePrice(0);  //sets the price to 0
        }

        //prints the summary of the symbol
        System.out.println("*********** Current Market ***********");
        System.out.printf("* %s  %sx%s - %sx%s [%s]%n",
                symbol, buyPrice, buyVolume, sellPrice, sellVolume, marketWidth);
        System.out.println("**************************************");

        CurrentMarketPublisher.getInstance().acceptCurrentMarket(symbol, buySide, sellSide);    //updates the buy and sell current market values in the book
    }
}
