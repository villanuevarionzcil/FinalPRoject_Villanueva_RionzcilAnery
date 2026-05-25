package dao;

import database.DBConnection;
import models.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PaymentDAO - CRUD and search for payments table.
 */
public class PaymentDAO implements CrudDAO<Payment> {

    @Override
    public void add(Payment p) throws Exception {
        String sql = "INSERT INTO payments (tenant_id, amount, payment_date, payment_method, remarks) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, p.getTenantId());
            ps.setDouble(2, p.getAmount());
            ps.setString(3, p.getPaymentDate());
            ps.setString(4, p.getPaymentMethod());
            ps.setString(5, p.getRemarks());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Payment p) throws Exception {
        String sql = "UPDATE payments SET tenant_id=?, amount=?, payment_date=?, payment_method=?, remarks=? WHERE payment_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, p.getTenantId());
            ps.setDouble(2, p.getAmount());
            ps.setString(3, p.getPaymentDate());
            ps.setString(4, p.getPaymentMethod());
            ps.setString(5, p.getRemarks());
            ps.setInt(6, p.getPaymentId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM payments WHERE payment_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Payment getById(int id) throws Exception {
        String sql = "SELECT p.*, CONCAT(s.first_name,' ',s.last_name) AS student_name, r.room_number " +
                     "FROM payments p " +
                     "JOIN tenants t ON p.tenant_id=t.tenant_id " +
                     "JOIN students s ON t.student_id=s.student_id " +
                     "JOIN rooms r ON t.room_id=r.room_id " +
                     "WHERE p.payment_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    @Override
    public List<Payment> getAll() throws Exception {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, CONCAT(s.first_name,' ',s.last_name) AS student_name, r.room_number " +
                     "FROM payments p " +
                     "JOIN tenants t ON p.tenant_id=t.tenant_id " +
                     "JOIN students s ON t.student_id=s.student_id " +
                     "JOIN rooms r ON t.room_id=r.room_id " +
                     "ORDER BY p.payment_date DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Search payments by student name, room, method, or date */
    public List<Payment> search(String keyword) throws Exception {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, CONCAT(s.first_name,' ',s.last_name) AS student_name, r.room_number " +
                     "FROM payments p " +
                     "JOIN tenants t ON p.tenant_id=t.tenant_id " +
                     "JOIN students s ON t.student_id=s.student_id " +
                     "JOIN rooms r ON t.room_id=r.room_id " +
                     "WHERE s.first_name LIKE ? OR s.last_name LIKE ? " +
                     "OR r.room_number LIKE ? OR p.payment_method LIKE ? OR p.payment_date LIKE ? " +
                     "ORDER BY p.payment_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Get all payments for a specific tenant */
    public List<Payment> getByTenantId(int tenantId) throws Exception {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, CONCAT(s.first_name,' ',s.last_name) AS student_name, r.room_number " +
                     "FROM payments p " +
                     "JOIN tenants t ON p.tenant_id=t.tenant_id " +
                     "JOIN students s ON t.student_id=s.student_id " +
                     "JOIN rooms r ON t.room_id=r.room_id " +
                     "WHERE p.tenant_id=? ORDER BY p.payment_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, tenantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Sum of all payments */
    public double getTotalRevenue() throws Exception {
        String sql = "SELECT SUM(amount) FROM payments";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        }
        return 0;
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment(
            rs.getInt("payment_id"),
            rs.getInt("tenant_id"),
            rs.getDouble("amount"),
            rs.getString("payment_date"),
            rs.getString("payment_method"),
            rs.getString("remarks")
        );
        p.setStudentName(rs.getString("student_name"));
        p.setRoomNumber(rs.getString("room_number"));
        return p;
    }
}
