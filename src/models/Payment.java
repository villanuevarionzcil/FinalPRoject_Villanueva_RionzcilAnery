package models;

/**
 * Payment - Transaction detail entity for monthly payments.
 * FK: tenant_id -> tenants
 */
public class Payment {

    private int    paymentId;
    private int    tenantId;
    private double amount;
    private String paymentDate;
    private String paymentMethod;
    private String remarks;

    // Joined display fields
    private String studentName;
    private String roomNumber;

    public Payment() {}

    public Payment(int tenantId, double amount, String paymentDate, String paymentMethod, String remarks) {
        this.tenantId      = tenantId;
        this.amount        = amount;
        this.paymentDate   = paymentDate;
        this.paymentMethod = paymentMethod;
        this.remarks       = remarks;
    }

    public Payment(int paymentId, int tenantId, double amount, String paymentDate, String paymentMethod, String remarks) {
        this.paymentId     = paymentId;
        this.tenantId      = tenantId;
        this.amount        = amount;
        this.paymentDate   = paymentDate;
        this.paymentMethod = paymentMethod;
        this.remarks       = remarks;
    }

    public int    getPaymentId()     { return paymentId; }
    public int    getTenantId()      { return tenantId; }
    public double getAmount()        { return amount; }
    public String getPaymentDate()   { return paymentDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getRemarks()       { return remarks; }
    public String getStudentName()   { return studentName; }
    public String getRoomNumber()    { return roomNumber; }

    public void setPaymentId(int paymentId)          { this.paymentId     = paymentId; }
    public void setTenantId(int tenantId)            { this.tenantId      = tenantId; }
    public void setAmount(double amount)             { this.amount        = amount; }
    public void setPaymentDate(String paymentDate)   { this.paymentDate   = paymentDate; }
    public void setPaymentMethod(String method)      { this.paymentMethod = method; }
    public void setRemarks(String remarks)           { this.remarks       = remarks; }
    public void setStudentName(String studentName)   { this.studentName   = studentName; }
    public void setRoomNumber(String roomNumber)     { this.roomNumber    = roomNumber; }

    @Override
    public String toString() {
        return "Payment #" + paymentId + " - PHP " + String.format("%.2f", amount) + " on " + paymentDate;
    }
}
