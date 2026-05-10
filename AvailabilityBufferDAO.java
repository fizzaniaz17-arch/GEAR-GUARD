package com.gearguard.dao;

import com.gearguard.model.AvailabilityBuffer;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for AvailabilityBuffer entity.
 */
public class AvailabilityBufferDAO {

    private final DatabaseConnection db;

    public AvailabilityBufferDAO() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean save(AvailabilityBuffer b) throws SQLException {
        String sql = """
            INSERT INTO availability_buffers
            (buffer_id, equipment_item_id, agreement_id, start_time, end_time,
             duration_hours, purpose)
            VALUES (?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, b.getBufferId());
            ps.setString(2, b.getEquipmentItemId());
            ps.setString(3, b.getAgreementId());
            ps.setString(4, b.getStartTime().toString());
            ps.setString(5, b.getEndTime().toString());
            ps.setInt(6,    b.getDurationHours());
            ps.setString(7, b.getPurpose().name());
            return ps.executeUpdate() > 0;
        }
    }

    public List<AvailabilityBuffer> findByItem(String itemId) throws SQLException {
        List<AvailabilityBuffer> result = new ArrayList<>();
        String sql = "SELECT * FROM availability_buffers WHERE equipment_item_id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, itemId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    private AvailabilityBuffer mapRow(ResultSet rs) throws SQLException {
        AvailabilityBuffer b = new AvailabilityBuffer();
        b.setBufferId(rs.getString("buffer_id"));
        b.setEquipmentItemId(rs.getString("equipment_item_id"));
        b.setAgreementId(rs.getString("agreement_id"));
        b.setStartTime(LocalDateTime.parse(rs.getString("start_time")));
        b.setEndTime(LocalDateTime.parse(rs.getString("end_time")));
        b.setDurationHours(rs.getInt("duration_hours"));
        b.setPurpose(AvailabilityBuffer.BufferPurpose.valueOf(rs.getString("purpose")));
        return b;
    }
}