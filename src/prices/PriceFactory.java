package prices;
import java.util.HashMap;
import java.util.Map;

public abstract class PriceFactory {

    private static final Map<Integer, Price> priceCollection = new HashMap<>(); //prices collection for flyweight pattern

    //make a price object from an integer
    public static Price makePrice(int value) {
        return priceCollection.computeIfAbsent(value, Price::new); //create a new Price object
    }

    //make a price object from a string
    public static Price makePrice(String stringValueIn) throws InvalidPriceException {
        String validPattern = "^(\\$)?-?((\\d{1,3}(,\\d{3})*|\\d+)(\\.|(\\.\\d{2}))?|\\.\\d{2})$"; //valid string pattern (regex)
        if (stringValueIn == null || stringValueIn.trim().isEmpty() || !stringValueIn.matches(validPattern)) {
            throw new InvalidPriceException("Invalid price String value:" + stringValueIn);
        }

        stringValueIn = stringValueIn.replace("$", "") //remove the "$"
                .replace(",", "")   //remove the ","
                .trim(); //remove special characters and empty spaces

        if (stringValueIn.contains(".")) { //if cents are present on the string
            if (stringValueIn.endsWith(".")){   //if the string ends with "."
                stringValueIn = stringValueIn.replace(".", "") + "00"; //replace the "." and add "00"
            } else {    //if the string does not end with "."
                stringValueIn = stringValueIn.replace(".", ""); //replace the "."
            }
        } else { //if no "." is present
            stringValueIn += "00"; //add "00"
        }

        return makePrice(Integer.parseInt(stringValueIn)); //convert to int and return a Price type
    }
}
