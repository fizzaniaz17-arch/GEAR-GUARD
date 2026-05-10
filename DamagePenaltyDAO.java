package com.gearguard.dao;

import com.gearguard.model.DamagePenalty;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for DamagePenalty entity.
 */
public class DamagePenaltyDAO {

    private final DatabaseConnection db;

    public DamagePenaltyDAO() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean save(DamagePenalty p) throws SQLException {
        String sql = """
            INSERT INTO damage_penalties
            (penalty_id, agreement_id, equipment_item_id, damage_type, amount,
             calculated_at, basis, penalty_status, is_paid, paid_at, notes)
            VALUES (?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1,  p.getPenaltyId());
            ps.setString(2,  p.getAgreementId());
            ps.setString(3,  p.getEquipmentItemId());
            ps.setString(4,  p.getDamageType());
            ps.setDouble(5,  p.getAmount() != null ? p.getAmount().doubleValue() : 0.0);
            ps.setString(6,  p.getCalculatedAt().toString());
            ps.setString(7,  p.getBasis() != null ? p.getBasis().name() : null);
            ps.setString(8,  p.getPenaltyStatus().name());
            ps.setInt(9,     p.isPaid() ? 1 : 0);
            ps.setString(10, p.getPaidAt() != null ? p.getPaidAt().toString() : null);
            ps.setString(11, p.getNotes());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(String penaltyId, DamagePenalty.PenaltyStatus status) throws SQLException {
        String sql = "UPDATE damage_penalties SET penalty_status=? WHERE penalty_id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, penaltyId);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<DamagePenalty> findById(String id) throws SQLException {
        String sql = "SELECT * FROM damage_penalties WHERE penalty_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public List<DamagePenalty> findByAgreement(String agreementId) throws SQLException {
        List<DamagePenalty> result = new ArrayList<>();
        String sql = "SELECT * FROM damage_penalties WHERE agreement_id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, agreementId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<DamagePenalty> findByCustomer(String customerId) throws SQLException {
        List<DamagePenalty> result = new ArrayList<>();
        String sql = """
            SELECT dp.* FROM damage_penalties dp
            JOIN rental_agreements ra ON dp.agreement_id = ra.agreement_id
            WHERE ra.customer_id = ?
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    private DamagePenalty mapRow(ResultSet rs) throws SQLException {
        DamagePenalty p = new DamagePenalty();
        p.setPenaltyId(rs.getString("penalty_id"));
        p.setAgreementId(rs.getString("agreement_id"));
        p.setEquipmentItemId(rs.getString("equipment_item_id"));
        p.setDamageType(rs.getString("damage_type"));
        p.setAmount(BigDecimal.valueOf(rs.getDouble("amount")));
        p.setCalculatedAt(LocalDateTime.parse(rs.getString("calculated_at")));
        String basis = rs.getString("basis");
        if (basis != null) p.setBasis(DamagePenalty.PenaltyBasis.valueOf(basis));
        p.setPenaltyStatus(DamagePenalty.PenaltyStatus.valueOf(rs.getString("penalty_status")));
        p.setPaid(rs.getInt("is_paid") == 1);
        String pa = rs.getString("paid_at");
        if (pa != null) p.setPaidAt(LocalDateTime.parse(pa));
        p.setNotes(rs.getString("notes"));
        return p;
    }
}