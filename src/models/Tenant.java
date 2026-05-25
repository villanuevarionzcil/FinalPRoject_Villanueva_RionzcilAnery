package models;

/**
 * Tenant - Transaction header entity linking a Student to a Room.
 * FK: student_id -> students, room_id -> rooms
 */
public class Tenant {

    private int    tenantId;
    private int    studentId;
    private int    roomId;
    private String startDate;
    private String endDate;
    private String status;

    // Joined display fields
    private String studentName;
    private String studentCode;
    private String roomNumber;
    private String roomTypeName;
    private double monthlyRate;

    public Tenant() {}

    public Tenant(int studentId, int roomId, String startDate, String endDate, String status) {
        this.studentId = studentId;
        this.roomId    = roomId;
        this.startDate = startDate;
        this.endDate   = endDate;
        this.status    = status;
    }

    public Tenant(int tenantId, int studentId, int roomId, String startDate, String endDate, String status) {
        this.tenantId  = tenantId;
        this.studentId = studentId;
        this.roomId    = roomId;
        this.startDate = startDate;
        this.endDate   = endDate;
        this.status    = status;
    }

    public int    getTenantId()     { return tenantId; }
    public int    getStudentId()    { return studentId; }
    public int    getRoomId()       { return roomId; }
    public String getStartDate()    { return startDate; }
    public String getEndDate()      { return endDate; }
    public String getStatus()       { return status; }
    public String getStudentName()  { return studentName; }
    public String getStudentCode()  { return studentCode; }
    public String getRoomNumber()   { return roomNumber; }
    public String getRoomTypeName() { return roomTypeName; }
    public double getMonthlyRate()  { return monthlyRate; }

    public void setTenantId(int tenantId)        { this.tenantId     = tenantId; }
    public void setStudentId(int studentId)      { this.studentId    = studentId; }
    public void setRoomId(int roomId)            { this.roomId       = roomId; }
    public void setStartDate(String startDate)   { this.startDate    = startDate; }
    public void setEndDate(String endDate)       { this.endDate      = endDate; }
    public void setStatus(String status)         { this.status       = status; }
    public void setStudentName(String name)      { this.studentName  = name; }
    public void setStudentCode(String code)      { this.studentCode  = code; }
    public void setRoomNumber(String roomNumber) { this.roomNumber   = roomNumber; }
    public void setRoomTypeName(String name)     { this.roomTypeName = name; }
    public void setMonthlyRate(double rate)      { this.monthlyRate  = rate; }

    @Override
    public String toString() {
        return "Tenant #" + tenantId + " - " + studentName + " | Room " + roomNumber;
    }
}
