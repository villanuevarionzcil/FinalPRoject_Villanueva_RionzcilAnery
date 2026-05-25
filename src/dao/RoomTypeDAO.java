package dao;

import database.DBConnection;
import models.RoomType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * RoomTypeDAO - Implements CRUD and search for room_types table.
 */
public class RoomTypeDAO implements CrudDAO<RoomType> {

    @Override
    public void add(RoomType rt) throws Exception {
        String sql = "INSERT INTO room_types (type_name, monthly_rate, max_occupants, description) VALUES (?,?,?,?)";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rt.getTypeName());
            ps.setDouble(2, rt.getMonthlyRate());
            ps.setInt(3, rt.getMaxOccupants());
            ps.setString(4, rt.getDescription());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(RoomType rt) throws Exception {
        String sql = "UPDATE room_types SET type_name=?, monthly_rate=?, max_occupants=?, description=? WHERE room_type_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, rt.getTypeName());
            ps.setDouble(2, rt.getMonthlyRate());
            ps.setInt(3, rt.getMaxOccupants());
            ps.setString(4, rt.getDescription());
            ps.setInt(5, rt.getRoomTypeId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM room_types WHERE room_type_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public RoomType getById(int id) throws Exception {
        String sql = "SELECT * FROM room_types WHERE room_type_id=?";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        }
        return null;
    }

    @Override
    public List<RoomType> getAll() throws Exception {
        List<RoomType> list = new ArrayList<>();
        String sql = "SELECT * FROM room_types ORDER BY type_name";
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    /** Search room types by name */
    public List<RoomType> search(String keyword) throws Exception {
        List<RoomType> list = new ArrayList<>();
        String sql = "SELECT * FROM room_types WHERE type_name LIKE ? ORDER BY type_name";
        try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private RoomType mapRow(ResultSet rs) throws SQLException {
        return new RoomType(
            rs.getInt("room_type_id"),
            rs.getString("type_name"),
            rs.getDouble("monthly_rate"),
            rs.getInt("max_occupants"),
            rs.getString("description")
        );
    }
}
