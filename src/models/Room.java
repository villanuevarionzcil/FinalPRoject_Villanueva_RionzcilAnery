package models;

/**
 * Room - Entity class representing a dormitory room.
 * Linked to RoomType via roomTypeId (FK).
 */
public class Room {

    private int    roomId;
    private String roomNumber;
    private int    floor;
    private int    roomTypeId;
    private String roomTypeName;   // Joined field for display
    private String status;
    private String notes;

    public Room() {}

    public Room(String roomNumber, int floor, int roomTypeId, String status, String notes) {
        this.roomNumber  = roomNumber;
        this.floor       = floor;
        this.roomTypeId  = roomTypeId;
        this.status      = status;
        this.notes       = notes;
    }

    public Room(int roomId, String roomNumber, int floor, int roomTypeId, String roomTypeName, String status, String notes) {
        this.roomId      = roomId;
        this.roomNumber  = roomNumber;
        this.floor       = floor;
        this.roomTypeId  = roomTypeId;
        this.roomTypeName = roomTypeName;
        this.status      = status;
        this.notes       = notes;
    }

    public int    getRoomId()       { return roomId; }
    public String getRoomNumber()   { return roomNumber; }
    public int    getFloor()        { return floor; }
    public int    getRoomTypeId()   { return roomTypeId; }
    public String getRoomTypeName() { return roomTypeName; }
    public String getStatus()       { return status; }
    public String getNotes()        { return notes; }

    public void setRoomId(int roomId)              { this.roomId       = roomId; }
    public void setRoomNumber(String roomNumber)    { this.roomNumber   = roomNumber; }
    public void setFloor(int floor)                { this.floor        = floor; }
    public void setRoomTypeId(int roomTypeId)      { this.roomTypeId   = roomTypeId; }
    public void setRoomTypeName(String name)       { this.roomTypeName = name; }
    public void setStatus(String status)           { this.status       = status; }
    public void setNotes(String notes)             { this.notes        = notes; }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (Floor " + floor + ")";
    }
}
