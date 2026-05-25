package dao;

import database.DBConnection;
import models.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * RoomDAO - CRUD and search for rooms table.
 * Joins with room_types for display.
 */
public class RoomDAO implements CrudDAO<Room> {

    @Override
    public void add(Room room) throws Exception {
        String sql = "INSERT INTO rooms (room_number, floor, room_type_id, status, notes) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getFloor());
            ps.setInt(3, room.getRoomTypeId());
            ps.setString(4, room.getStatus());
            ps.setString(5, room.getNotes());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Room room) throws Exception {
        String sql = "UPDATE rooms SET room_number=?, floor=?, room_type_id=?, status=?, notes=? WHERE room_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getFloor());
            ps.setInt(3, room.getRoomTypeId());
            ps.setString(4, room.getStatus());
            ps.setString(5, room.getNotes());
            ps.setInt(6, room.getRoomId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM rooms WHERE room_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Room getById(int id) throws Exception {
        String sql = "SELECT r.*, rt.type_name FROM rooms r JOIN room_types rt ON r.room_type_id=rt.room_type_id WHERE r.room_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    @Override
    public List<Room> getAll() throws Exception {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.*, rt.type_name FROM rooms r JOIN room_types rt ON r.room_type_id=rt.room_type_id ORDER BY r.floor, r.room_number";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Search rooms by room number, floor, type name, or status */
    public List<Room> search(String keyword) throws Exception {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.*, rt.type_name FROM rooms r " +
                     "JOIN room_types rt ON r.room_type_id=rt.room_type_id " +
                     "WHERE r.room_number LIKE ? OR r.status LIKE ? OR rt.type_name LIKE ? " +
                     "ORDER BY r.floor, r.room_number";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Get only available rooms (for tenant assignment) */
    public List<Room> getAvailableRooms() throws Exception {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.*, rt.type_name FROM rooms r " +
                     "JOIN room_types rt ON r.room_type_id=rt.room_type_id " +
                     "WHERE r.status='Available' ORDER BY r.room_number";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Count rooms by status */
    public int countByStatus(String status) throws Exception {
        String sql = "SELECT COUNT(*) FROM rooms WHERE status=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        return new Room(
            rs.getInt("room_id"),
            rs.getString("room_number"),
            rs.getInt("floor"),
            rs.getInt("room_type_id"),
            rs.getString("type_name"),
            rs.getString("status"),
            rs.getString("notes")
        );
    }
}
