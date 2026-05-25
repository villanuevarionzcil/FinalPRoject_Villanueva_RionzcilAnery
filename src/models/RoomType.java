package models;

/**
 * RoomType - Entity class representing a room category.
 * Demonstrates encapsulation: private fields with public getters/setters.
 */
public class RoomType {

    private int    roomTypeId;
    private String typeName;
    private double monthlyRate;
    private int    maxOccupants;
    private String description;

    // Default constructor
    public RoomType() {}

    // Parameterized constructor (for new records)
    public RoomType(String typeName, double monthlyRate, int maxOccupants, String description) {
        this.typeName     = typeName;
        this.monthlyRate  = monthlyRate;
        this.maxOccupants = maxOccupants;
        this.description  = description;
    }

    // Full constructor (for loaded records)
    public RoomType(int roomTypeId, String typeName, double monthlyRate, int maxOccupants, String description) {
        this.roomTypeId   = roomTypeId;
        this.typeName     = typeName;
        this.monthlyRate  = monthlyRate;
        this.maxOccupants = maxOccupants;
        this.description  = description;
    }

    // Getters
    public int    getRoomTypeId()   { return roomTypeId; }
    public String getTypeName()     { return typeName; }
    public double getMonthlyRate()  { return monthlyRate; }
    public int    getMaxOccupants() { return maxOccupants; }
    public String getDescription()  { return description; }

    // Setters
    public void setRoomTypeId(int roomTypeId)     { this.roomTypeId   = roomTypeId; }
    public void setTypeName(String typeName)       { this.typeName     = typeName; }
    public void setMonthlyRate(double monthlyRate) { this.monthlyRate  = monthlyRate; }
    public void setMaxOccupants(int maxOccupants)  { this.maxOccupants = maxOccupants; }
    public void setDescription(String description) { this.description  = description; }

    @Override
    public String toString() {
        return typeName + " (PHP " + String.format("%.2f", monthlyRate) + "/mo)";
    }
}
