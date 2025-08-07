package trading;

import prices.Price;

public interface Tradable {
    String getId();
    int getOriginalVolume();
    void setRemainingVolume(int newVol);
    int getRemainingVolume();
    void  setCancelledVolume(int newVol);
    int getCancelledVolume();
    void setFilledVolume(int newVol);
    int getFilledVolume();
    TradableDTO makeTradableDTO();
    Price getPrice();
    BookSide getSide();
    String getUser();
    String getProduct();
}

