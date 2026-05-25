package dao;

import database.DBConnection;
import models.Tenant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TenantDAO - CRUD and search for tenants table.
 * Handles room occupancy status updates automatically.
 */
public class TenantDAO implements CrudDAO<Tenant> {

    @Override
    public void add(Tenant t) throws Exception {
        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try {
            // Insert tenant
            String sql = "INSERT INTO tenants (student_id, room_id, start_date, end_date, status) VALUES (?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, t.getStudentId());
                ps.setInt(2, t.getRoomId());
                ps.setString(3, t.getStartDate());
                ps.setString(4, t.getEndDate() == null || t.getEndDate().isEmpty() ? null : t.getEndDate());
                ps.setString(5, t.getStatus());
                ps.executeUpdate();
            }
            // Update room status to Occupied
            if ("Active".equals(t.getStatus())) {
                String updateRoom = "UPDATE rooms SET status='Occupied' WHERE room_id=?";
                try (PreparedStatement ps = conn.prepareStatement(updateRoom)) {
                    ps.setInt(1, t.getRoomId());
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public void update(Tenant t) throws Exception {
        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try {
            String sql = "UPDATE tenants SET student_id=?, room_id=?, start_date=?, end_date=?, status=? WHERE tenant_id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, t.getStudentId());
                ps.setInt(2, t.getRoomId());
                ps.setString(3, t.getStartDate());
                ps.setString(4, t.getEndDate() == null || t.getEndDate().isEmpty() ? null : t.getEndDate());
                ps.setString(5, t.getStatus());
                ps.setInt(6, t.getTenantId());
                ps.executeUpdate();
            }
            // Update room status based on tenant status
            String roomStatus = "Active".equals(t.getStatus()) ? "Occupied" : "Available";
            String updateRoom = "UPDATE rooms SET status=? WHERE room_id=?";
            try (PreparedStatement ps = conn.prepareStatement(updateRoom)) {
                ps.setString(1, roomStatus);
                ps.setInt(2, t.getRoomId());
                ps.executeUpdate();
            }
            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public void delete(int id) throws Exception {
        // First get room_id for status reset
        Tenant t = getById(id);
        Connection conn = DBConnection.getConnection();
        conn.setAutoCommit(false);
        try {
            String sql = "DELETE FROM tenants WHERE tenant_id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            if (t != null) {
                String updateRoom = "UPDATE rooms SET status='Available' WHERE room_id=?";
                try (PreparedStatement ps = conn.prepareStatement(updateRoom)) {
                    ps.setInt(1, t.getRoomId());
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    @Override
    public Tenant getById(int id) throws Exception {
        String sql = "SELECT t.*, s.first_name, s.last_name, s.student_code, r.room_number, rt.type_name, rt.monthly_rate " +
                     "FROM tenants t " +
                     "JOIN students s ON t.student_id = s.student_id " +
                     "JOIN rooms r ON t.room_id = r.room_id " +
                     "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                     "WHERE t.tenant_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    @Override
    public List<Tenant> getAll() throws Exception {
        List<Tenant> list = new ArrayList<>();
        String sql = "SELECT t.*, s.first_name, s.last_name, s.student_code, r.room_number, rt.type_name, rt.monthly_rate " +
                     "FROM tenants t " +
                     "JOIN students s ON t.student_id = s.student_id " +
                     "JOIN rooms r ON t.room_id = r.room_id " +
                     "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                     "ORDER BY t.start_date DESC";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Search tenants by student name, code, room number, or status */
    public List<Tenant> search(String keyword) throws Exception {
        List<Tenant> list = new ArrayList<>();
        String sql = "SELECT t.*, s.first_name, s.last_name, s.student_code, r.room_number, rt.type_name, rt.monthly_rate " +
                     "FROM tenants t " +
                     "JOIN students s ON t.student_id = s.student_id " +
                     "JOIN rooms r ON t.room_id = r.room_id " +
                     "JOIN room_types rt ON r.room_type_id = rt.room_type_id " +
                     "WHERE s.first_name LIKE ? OR s.last_name LIKE ? OR s.student_code LIKE ? " +
                     "OR r.room_number LIKE ? OR t.status LIKE ? " +
                     "ORDER BY t.start_date DESC";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Count active tenants */
    public int countActive() throws Exception {
        String sql = "SELECT COUNT(*) FROM tenants WHERE status='Active'";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Tenant mapRow(ResultSet rs) throws SQLException {
        Tenant t = new Tenant(
            rs.getInt("tenant_id"),
            rs.getInt("student_id"),
            rs.getInt("room_id"),
            rs.getString("start_date"),
            rs.getString("end_date"),
            rs.getString("status")
        );
        t.setStudentName(rs.getString("first_name") + " " + rs.getString("last_name"));
        t.setStudentCode(rs.getString("student_code"));
        t.setRoomNumber(rs.getString("room_number"));
        t.setRoomTypeName(rs.getString("type_name"));
        t.setMonthlyRate(rs.getDouble("monthly_rate"));
        return t;
    }
}
