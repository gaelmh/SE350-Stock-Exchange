package trading;
import java.util.HashMap;
import java.util.Random;
import prices.InvalidPriceException;
import user.InvalidUserException;
import user.UserManager;

public class ProductManager {

    private static ProductManager instance;
    private final HashMap<String, ProductBook> allBooks = new HashMap<>();
    private final Random random = new Random();

    //Facade, Singleton
    private ProductManager() { }

    //get the instance of the Singleton
    public static ProductManager getInstance() {
        if (instance == null)
            instance = new ProductManager();
        return instance;
    }

    //adds a new ProductBook object
    public void addProduct(String symbol) throws InvalidBookException {
        if (symbol == null || !symbol.matches("^[A-Za-z0-9.]{1,5}$")) {
            throw new InvalidBookException("Book symbol cannot be null.");
        }
        allBooks.put(symbol.toUpperCase(), new ProductBook(symbol));    //puts a ProductBook object in a hash map with all objects
    }

    //gets the PrdocutBook
    public ProductBook getProductBook(String symbol) throws InvalidBookException {
        if (!allBooks.containsKey(symbol.toUpperCase())) throw new InvalidBookException(symbol + " does not exist.");
        return allBooks.get(symbol.toUpperCase());  //get the ProductBook object associated with the symbol passed in
    }

    //selects a random product
    public String getRandomProduct() throws InvalidUserException {
        if (allBooks.isEmpty()) throw new InvalidUserException("Books collection is empty.");
        String[] symbols = allBooks.keySet().toArray(new String[0]);    //creates a list of all books
        int randomIndex = random.nextInt(symbols.length);   //gets a random index
        return symbols[randomIndex];
    }

    //adds the tradable to the product book
    public TradableDTO addTradable(Tradable o) throws InvalidTradableException, InvalidBookException,
            InvalidPriceException, InvalidUserException {
        if (o == null) throw new InvalidTradableException("Tradable cannot be null.");
        ProductBook book = getProductBook(o.getProduct());  //gets the product book
        TradableDTO dto = book.add(o);  //add the tradable
        UserManager.getInstance().updateTradable(o.getUser(), dto); //updates the tradable
        return dto;
    }

    //adds a new quote to the product book
    public TradableDTO[] addQuote(Quote q) throws InvalidQuoteException, InvalidBookException,
            InvalidPriceException, InvalidTradableException, InvalidUserException {
        if (q == null) throw new InvalidQuoteException("Quote cannot be null.");
        ProductBook book = getProductBook(q.getSymbol());   //gets the product book associated with the quote symbol
        book.removeQuotesForUser(q.getUser());  //removes the quote for the user
        TradableDTO buyDTO = this.addTradable(q.getQuoteSide(BookSide.BUY));    //retrieves the BUY side of the quote
        TradableDTO sellDTO = this.addTradable(q.getQuoteSide(BookSide.SELL));  //retrieves the SELL side of the quote
        return new TradableDTO[] {buyDTO, sellDTO};
    }

    //cancels a tradable order from the product book
    public TradableDTO cancel(TradableDTO o) throws InvalidTradableException, InvalidBookException,
            InvalidOrderException, InvalidUserException, InvalidPriceException {
        if (o == null) throw new InvalidTradableException("Tradable cannot be null.");
        ProductBook book = getProductBook(o.product()); //gets the product book associated with the tradable
        TradableDTO cancelledDTO = book.cancel(o.side(), o.tradableId());   //cancels the tradable
        if (cancelledDTO != null) { //if the cancel was successful (not null)
            return cancelledDTO;    //returns the tradable
        } else{
            System.out.println("Failed to cancel tradable.");
            return null;
        }
    }

    //cancels all quotes from a user associated with a given product
    public TradableDTO[] cancelQuote(String symbol, String  user) throws InvalidBookException, InvalidUserException,
            InvalidQuoteException, InvalidTradableException, InvalidPriceException {
        if (symbol == null) throw new InvalidBookException("Product symbol cannot be null");
        if (user == null) throw new InvalidUserException("User cannot be null.");
        if (!allBooks.containsKey(symbol.toUpperCase())) throw new InvalidBookException(symbol + " does not exist.");
        ProductBook book = getProductBook(symbol);  //gets the product for the given symbol
        return book.removeQuotesForUser(user);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (ProductBook book : allBooks.values()) {
            sb.append(book.toString()).append("\n");
        }
        return sb.toString();
    }
}


