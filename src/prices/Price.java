package prices;

import java.util.Objects;

public class Price implements Comparable<Price> {

    private final int cents;

    //constructor
    public Price(int cents) {
        this.cents = cents;
    }

    //check if the value is negative
    public boolean isNegative() {
        return cents < 0;
    }

    //add price2 to price1
    public Price add(Price p) throws InvalidPriceException {
        if (p == null) throw new InvalidPriceException("Cannot add null to a Price object");
        return PriceFactory.makePrice(this.cents + p.cents);
        }

    //subtract price2 from price1
    public Price subtract(Price p) throws InvalidPriceException {
        if (p == null) throw new InvalidPriceException("Cannot subtract null to a Price object");
        return PriceFactory.makePrice(this.cents - p.cents);
    }

    //multiply price by a constant
    public Price multiply(int n) {
        return PriceFactory.makePrice(this.cents * n);
    }

    //check if price1 is greater than or equal to price2
    public boolean greaterOrEqual(Price p) throws InvalidPriceException {
        if (p == null) throw new InvalidPriceException("Cannot check greater than or equal with a null");
        return this.cents >= p.cents;
    }

    //check if price1 is less than or equal to price2
    public boolean lessOrEqual(Price p) throws InvalidPriceException { //add exemption
        if (p == null) throw new InvalidPriceException("Cannot check less than or equal with a null");;
        return this.cents <= p.cents;
    }

    //check if price1 is greater than price2
    public boolean greaterThan(Price p) throws InvalidPriceException {
        if (p == null) throw new InvalidPriceException("Cannot check greater than with a null");
        return this.cents > p.cents;
    }

    //check if price1 is less than price2
    public boolean lessThan(Price p) throws InvalidPriceException {
        if (p == null) throw new InvalidPriceException("Cannot check less than with a null");
        return this.cents < p.cents;
    }

    @Override
    //check is price1 and price2 are equal
    public boolean equals(Object o) { //
        if (o == null || getClass() != o.getClass()) return false;
        Price price = (Price) o;
        return cents == price.cents;
    }

    @Override
    //compare price2 with price1
    public int compareTo(Price p){
        if (p == null) return -1;
        return this.cents - p.cents;
    }

    @Override
    //standard print statement
    public String toString() {
        return String.format("$%,.2f", cents/100.0);
    }

    @Override
    //create a hash for the objects
    public int hashCode() {
        return Objects.hashCode(cents);
    }
}
