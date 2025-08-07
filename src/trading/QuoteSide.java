package trading;
import prices.Price;
import prices.InvalidPriceException;
import user.InvalidUserException;

public class QuoteSide implements Tradable{

    private final String user;
    private final String product;
    private final Price price;
    private final BookSide side;
    private final int originalVolume;
    private int remainingVolume;
    private int cancelledVolume;
    private int filledVolume;
    private final String id;

    public QuoteSide(String user, String product, Price price, int originalVolume, BookSide side) //ASK IF THE BOOKSIDE SHOULD BE ADDED (NOT IN THE INSTRUCTIONS)
            throws InvalidPriceException, InvalidOrderException, InvalidUserException {
        if (user == null || !user.matches("^[A-Z]{3}$")) {
            throw new InvalidUserException("User must be a 3-letter code (i.e. XRF, BBT, KNT, etc.)");
        }
        if (product == null || !product.matches("^[A-Za-z0-9.]{1,5}$")) {
            throw new InvalidOrderException("Product must be 1-5 numbers/letters long (i.e., WMT, F, 3M, GOOGL, WOOF, AKO.A, etc.)");
        }
        if (price == null) throw new InvalidPriceException("Price cannot be null");
        if (originalVolume <= 0 || originalVolume >= 10000) {
            throw new InvalidVolumeException("Original volume must be between 1 and 9999");
        }
        if (side == null) throw new InvalidOrderException("Side cannot be null");

        this.user = user.toUpperCase();
        this.product = product.toUpperCase();
        this.price = price;
        this.side = side;
        this.originalVolume = originalVolume;
        setRemainingVolume(originalVolume);
        setCancelledVolume(0);
        setFilledVolume(0);
        this.id = generateId();
    }

    //generate the Id
    private String generateId() {
        return user + product + price.toString() + System.nanoTime();
    }

    //get the Id
    @Override
    public String getId() {
        return id;
    }

    //get the Original Volume
    @Override
    public int getOriginalVolume() {
        return originalVolume;
    }

    //set tHE Original Volume
    @Override
    public void setRemainingVolume(int newVol) {
        if (newVol < 0) throw new InvalidVolumeException("Remaining volume cannot be negative.");
        this.remainingVolume = newVol;
    }

    //get the Remaining Volume
    @Override
    public int getRemainingVolume() {
        return remainingVolume;
    }

    //set the Cancelled Volume
    @Override
    public void setCancelledVolume(int newVol) {
        if (newVol < 0) throw new InvalidVolumeException("Cancelled volume cannot be negative.");
        this.cancelledVolume = newVol;
    }

    //get the Cancelled Volume
    @Override
    public int getCancelledVolume() {
        return cancelledVolume;
    }

    //set the Filled Volume
    @Override
    public void setFilledVolume(int newVol) {
        if (newVol < 0) throw new InvalidVolumeException("Filled volume cannot be negative.");
        this.filledVolume = newVol;
    }

    //get the Filled Volume
    @Override
    public int getFilledVolume() {
        return filledVolume;
    }

    //create a new Data Transfer Object
    @Override
    public TradableDTO makeTradableDTO() {
        return new TradableDTO(user, side, product, price, originalVolume,
                remainingVolume, filledVolume, cancelledVolume, id);
    }

    //get the price
    @Override
    public Price getPrice() {
        return price;
    }

    //get the side
    @Override
    public BookSide getSide() {
        return side;
    }

    //get the user
    @Override
    public String getUser() {
        return user;
    }

    //get the product
    @Override
    public String getProduct() {
        return product;
    }

    //customize the toString method
    @Override
    public String toString() {
        return String.format("%s %s side quote for %s: Price: %s, Orig Vol: %s, Rem Vol: %s, Fill Vol: %s, Cxl'd Vol: %s, ID: %s",
                user, side, product, price, originalVolume, remainingVolume, filledVolume, cancelledVolume, id);
    }
}
