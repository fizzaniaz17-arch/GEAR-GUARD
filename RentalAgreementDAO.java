package com.gearguard.dao;

import com.gearguard.model.RentalAgreement;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for RentalAgreement entity.
 */
public class RentalAgreementDAO {

    private final DatabaseConnection db;

    public RentalAgreementDAO() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean save(RentalAgreement ag) throws SQLException {
        String sql = """
            INSERT INTO rental_agreements
            (agreement_id, customer_id, start_date, end_date, status,
             total_cost, deposit_amount, deposit_paid, created_at,
             pre_inspection_id, return_inspection_id, buffer_window_id)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, ag.getAgreementId());
            ps.setString(2, ag.getCustomerId());
            ps.setString(3, ag.getStartDate().toString());
            ps.setString(4, ag.getEndDate().toString());
            ps.setString(5, ag.getStatus().name());
            ps.setDouble(6, ag.getTotalCost() != null ? ag.getTotalCost().doubleValue() : 0.0);
            ps.setDouble(7, ag.getDepositAmount() != null ? ag.getDepositAmount().doubleValue() : 0.0);
            ps.setInt(8, ag.isDepositPaid() ? 1 : 0);
            ps.setString(9, ag.getCreatedAt().toString());
            ps.setString(10, ag.getPreInspectionId());
            ps.setString(11, ag.getReturnInspectionId());
            ps.setString(12, ag.getBufferWindowId());
            boolean saved = ps.executeUpdate() > 0;

            // Save equipment links
            if (saved) {
                for (String itemId : ag.getEquipmentItemIds()) {
                    String linkSql = "INSERT OR IGNORE INTO agreement_equipment VALUES (?,?)";
                    try (PreparedStatement lps = db.getConnection().prepareStatement(linkSql)) {
                        lps.setString(1, ag.getAgreementId());
                        lps.setString(2, itemId);
                        lps.executeUpdate();
                    }
                }
            }
            return saved;
        }
    }

    public boolean updateStatus(String agreementId, RentalAgreement.AgreementStatus status) throws SQLException {
        String sql = "UPDATE rental_agreements SET status=? WHERE agreement_id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, agreementId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(RentalAgreement ag) throws SQLException {
        String sql = """
            UPDATE rental_agreements SET status=?, total_cost=?, deposit_amount=?,
            deposit_paid=?, pre_inspection_id=?, return_inspection_id=?, buffer_window_id=?
            WHERE agreement_id=?
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, ag.getStatus().name());
            ps.setDouble(2, ag.getTotalCost() != null ? ag.getTotalCost().doubleValue() : 0.0);
            ps.setDouble(3, ag.getDepositAmount() != null ? ag.getDepositAmount().doubleValue() : 0.0);
            ps.setInt(4, ag.isDepositPaid() ? 1 : 0);
            ps.setString(5, ag.getPreInspectionId());
            ps.setString(6, ag.getReturnInspectionId());
            ps.setString(7, ag.getBufferWindowId());
            ps.setString(8, ag.getAgreementId());
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<RentalAgreement> findById(String id) throws SQLException {
        String sql = "SELECT * FROM rental_agreements WHERE agreement_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                RentalAgreement ag = mapRow(rs);
                loadEquipmentIds(ag);
                return Optional.of(ag);
            }
        }
        return Optional.empty();
    }

    public List<RentalAgreement> findByCustomer(String customerId) throws SQLException {
        List<RentalAgreement> result = new ArrayList<>();
        String sql = "SELECT * FROM rental_agreements WHERE customer_id=? ORDER BY created_at DESC";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RentalAgreement ag = mapRow(rs);
                loadEquipmentIds(ag);
                result.add(ag);
            }
        }
        return result;
    }

    public List<RentalAgreement> findAll() throws SQLException {
        List<RentalAgreement> result = new ArrayList<>();
        String sql = "SELECT * FROM rental_agreements ORDER BY created_at DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                RentalAgreement ag = mapRow(rs);
                loadEquipmentIds(ag);
                result.add(ag);
            }
        }
        return result;
    }

    /** Find agreements with IN_USE or RETURNED status — for return inspection */
    public List<RentalAgreement> findActiveOrReturned() throws SQLException {
        List<RentalAgreement> result = new ArrayList<>();
        String sql = "SELECT * FROM rental_agreements WHERE status IN " +
                "('CONFIRMED','PICKUP_READY','IN_USE','RETURNED','UNDER_INSPECTION'," +
                "'INSPECTION_APPROVED') ORDER BY start_date DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                RentalAgreement ag = mapRow(rs);
                loadEquipmentIds(ag);
                result.add(ag);
            }
        }
        return result;
    }

    private void loadEquipmentIds(RentalAgreement ag) throws SQLException {
        String sql = "SELECT item_id FROM agreement_equipment WHERE agreement_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, ag.getAgreementId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) ag.getEquipmentItemIds().add(rs.getString("item_id"));
        }
    }

    private RentalAgreement mapRow(ResultSet rs) throws SQLException {
        RentalAgreement ag = new RentalAgreement();
        ag.setAgreementId(rs.getString("agreement_id"));
        ag.setCustomerId(rs.getString("customer_id"));
        ag.setStartDate(LocalDateTime.parse(rs.getString("start_date")));
        ag.setEndDate(LocalDateTime.parse(rs.getString("end_date")));
        ag.setStatus(RentalAgreement.AgreementStatus.valueOf(rs.getString("status")));
        ag.setTotalCost(BigDecimal.valueOf(rs.getDouble("total_cost")));
        ag.setDepositAmount(BigDecimal.valueOf(rs.getDouble("deposit_amount")));
        ag.setDepositPaid(rs.getInt("deposit_paid") == 1);
        ag.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        ag.setPreInspectionId(rs.getString("pre_inspection_id"));
        ag.setReturnInspectionId(rs.getString("return_inspection_id"));
        ag.setBufferWindowId(rs.getString("buffer_window_id"));
        return ag;
    }
}