package ph.butuan.smarttraffic.model;

public class Location {
    private long id;
    private String name;
    private String barangay;
    private String streetName;
    private String description;

    public Location(long id, String name, String barangay, String streetName, String description) {
        setId(id);
        setName(name);
        setBarangay(barangay);
        setStreetName(streetName);
        setDescription(description);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("Location ID cannot be negative.");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "Location name");
    }

    public String getBarangay() {
        return barangay;
    }

    public void setBarangay(String barangay) {
        this.barangay = requireText(barangay, "Barangay");
    }

    public String getStreetName() {
        return streetName;
    }

    public void setStreetName(String streetName) {
        this.streetName = requireText(streetName, "Street name");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    @Override
    public String toString() {
        return name + " - " + barangay;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }
}
