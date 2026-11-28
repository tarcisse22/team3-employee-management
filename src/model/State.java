package model;

/** One row of the states table (2-letter abbreviation). */
public class State {
    private int stateID;
    private String abbreviation;

    public State() { }

    public State(int stateID, String abbreviation) {
        this.stateID = stateID;
        this.abbreviation = abbreviation;
    }

    public int getStateID() { return stateID; }
    public void setStateID(int stateID) { this.stateID = stateID; }

    public String getAbbreviation() { return abbreviation; }
    public void setAbbreviation(String abbreviation) { this.abbreviation = abbreviation; }

    @Override
    public String toString() { return abbreviation; }
}
