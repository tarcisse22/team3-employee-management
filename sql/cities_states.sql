-- Address rows need a city and a state. The shared dump creates the tables
-- and leaves them empty. This adds Atlanta and GA so add-employee can save an address.
-- empID is unchanged. It is still assigned in Java as MAX(empID) + 1.

INSERT IGNORE INTO states (stateID, abbreviation) VALUES (1, 'GA');
INSERT IGNORE INTO cities (cityID, cityName) VALUES (1, 'Atlanta');
