package trading;

import prices.Price;

public record TradableDTO(String user, BookSide side, String product, Price price, int originalVolume, int remainingVolume,
                         int filledVolume, int cancelledVolume, String tradableId) {

    //second constructor that serves to initialize the values for the parameters
    public TradableDTO(Tradable tradable) {
        this(
                tradable.getUser(),
                tradable.getSide(),
                tradable.getProduct(),
                tradable.getPrice(),
                tradable.getOriginalVolume(),
                tradable.getRemainingVolume(),
                tradable.getFilledVolume(),
                tradable.getCancelledVolume(),
                tradable.getId()
        );
    }
}
