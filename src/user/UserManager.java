package user;
import trading.TradableDTO;
import trading.InvalidTradableException;
import java.util.TreeMap;

public final class UserManager {

    private static UserManager instance;
    private final TreeMap<String, User> users = new TreeMap<>();

    //Facade, Singleton
    private UserManager() { }

    //get the instance of the Singleton
    public static UserManager getInstance() {
        if (instance == null)
            instance = new UserManager();
        return instance;
    }

    //create a new user object for each User Id
    public void init(String[] usersIn) throws InvalidUserException {
        if (usersIn == null) throw new InvalidUserException("Users cannot be null.");
        for (String id : usersIn) { //for each incoming user
            users.put(id.toUpperCase(), new User(id));  //put the user in the users tree map
        }
    }

    //updates the tradable for a specific user
    public void updateTradable(String userId, TradableDTO o) throws InvalidUserException, InvalidTradableException {
        if (userId == null) throw new InvalidUserException("User cannot be null");
        if (o == null) throw new InvalidTradableException("Tradable cannot be null");
        if (!users.containsKey(userId.toUpperCase())) throw new InvalidUserException(userId + " does not exist.");
        User userToUpdate = users.get(userId.toUpperCase());    //gets the user to update
        userToUpdate.updateTradable(o); //updates the tradable for that user
    }

    //allows to get individual User objects
    public User getUser(String userId) throws InvalidUserException {
        if (userId == null || !users.containsKey(userId)) throw new InvalidUserException("Invalid User.");
        return users.get(userId.toUpperCase());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (User user : users.values()) {
            if (!first) {
                sb.append("\n");
            } else {
                first = false;
            }
            sb.append("\t").append(user.toString()).append("\n");
        }
        return sb.toString();
    }
}