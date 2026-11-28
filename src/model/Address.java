package model;

/** One row of the addresses table. City and state are their own objects (3rd normal form). */
public class Address {
    private int addressID;
    private int empID;
    private String street;
    private City city;
    private State state;
    private String zip;

    public Address() { }

    public Address(int addressID, int empID, String street, City city, State state, String zip) {
        this.addressID = addressID;
        this.empID = empID;
        this.street = street;
        this.city = city;
        this.state = state;
        this.zip = zip;
    }

    public int getAddressID() { return addressID; }
    public void setAddressID(int addressID) { this.addressID = addressID; }

    public int getEmpID() { return empID; }
    public void setEmpID(int empID) { this.empID = empID; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public City getCity() { return city; }
    public void setCity(City city) { this.city = city; }

    public State getState() { return state; }
    public void setState(State state) { this.state = state; }

    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }

    @Override
    public String toString() {
        return street + ", " + city + ", " + state + " " + zip;
    }
}
