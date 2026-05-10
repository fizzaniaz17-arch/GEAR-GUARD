package com.gearguard.dao;

import com.gearguard.model.EquipmentItem;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for EquipmentItem entity.
 */
public class EquipmentDAO {

    private final DatabaseConnection db;

    public EquipmentDAO() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean save(EquipmentItem item) throws SQLException {
        String sql = """
            INSERT INTO equipment_items
            (item_id, serial_number, name, type, health_score, status, market_value,
             flight_hours, shutter_count, description, kit_id, last_inspected,
             min_health_threshold, rental_price_per_day)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, item.getItemId());
            ps.setString(2, item.getSerialNumber());
            ps.setString(3, item.getName());
            ps.setString(4, item.getType().name());
            ps.setInt(5, item.getHealthScore());
            ps.setString(6, item.getStatus().name());
            ps.setDouble(7, item.getMarketValue() != null ? item.getMarketValue().doubleValue() : 0.0);
            ps.setDouble(8, item.getFlightHours());
            ps.setInt(9, item.getShutterCount());
            ps.setString(10, item.getDescription());
            ps.setString(11, item.getKitId());
            ps.setString(12, item.getLastInspected() != null ? item.getLastInspected().toString() : null);
            ps.setInt(13, item.getMinHealthThreshold());
            ps.setDouble(14, 50.0); // default price
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(String itemId, EquipmentItem.ItemStatus status) throws SQLException {
        String sql = "UPDATE equipment_items SET status=? WHERE item_id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateHealthScore(String itemId, int newScore) throws SQLException {
        String sql = "UPDATE equipment_items SET health_score=? WHERE item_id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, newScore);
            ps.setString(2, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<EquipmentItem> findById(String itemId) throws SQLException {
        String sql = "SELECT * FROM equipment_items WHERE item_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, itemId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public List<EquipmentItem> findAvailable() throws SQLException {
        List<EquipmentItem> result = new ArrayList<>();
        String sql = "SELECT * FROM equipment_items WHERE status = 'AVAILABLE' ORDER BY name";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<EquipmentItem> findAll() throws SQLException {
        List<EquipmentItem> result = new ArrayList<>();
        String sql = "SELECT * FROM equipment_items ORDER BY name";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<EquipmentItem> findByType(String type) throws SQLException {
        List<EquipmentItem> result = new ArrayList<>();
        String sql = "SELECT * FROM equipment_items WHERE type = ? ORDER BY name";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    /** Returns items assigned to a specific rental agreement. */
    public List<EquipmentItem> findByAgreement(String agreementId) throws SQLException {
        List<EquipmentItem> result = new ArrayList<>();
        String sql = """
            SELECT e.* FROM equipment_items e
            JOIN agreement_equipment ae ON e.item_id = ae.item_id
            WHERE ae.agreement_id = ?
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, agreementId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    private EquipmentItem mapRow(ResultSet rs) throws SQLException {
        EquipmentItem item = new EquipmentItem();
        item.setItemId(rs.getString("item_id"));
        item.setSerialNumber(rs.getString("serial_number"));
        item.setName(rs.getString("name"));
        item.setType(EquipmentItem.EquipmentType.valueOf(rs.getString("type")));
        item.setHealthScore(rs.getInt("health_score"));
        item.setStatus(EquipmentItem.ItemStatus.valueOf(rs.getString("status")));
        item.setMarketValue(BigDecimal.valueOf(rs.getDouble("market_value")));
        item.setFlightHours(rs.getDouble("flight_hours"));
        item.setShutterCount(rs.getInt("shutter_count"));
        item.setDescription(rs.getString("description"));
        item.setKitId(rs.getString("kit_id"));
        String li = rs.getString("last_inspected");
        if (li != null) {
            try {
                item.setLastInspected(li.contains("T")
                        ? java.time.LocalDateTime.parse(li)
                        : java.time.LocalDate.parse(li).atStartOfDay());
            } catch (Exception ignored) {}
        }
        item.setMinHealthThreshold(rs.getInt("min_health_threshold"));
        return item;
    }
}