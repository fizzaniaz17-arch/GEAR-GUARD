package com.gearguard.dao;

import com.gearguard.model.DamageDispute;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for DamageDispute entity.
 */
public class DamageDisputeDAO {

    private final DatabaseConnection db;

    public DamageDisputeDAO() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean save(DamageDispute d) throws SQLException {
        String sql = """
            INSERT INTO damage_disputes
            (dispute_id, penalty_id, agreement_id, customer_id, status, description,
             evidence_urls, submitted_at, resolved_at, resolution_note,
             physical_evidence_pending, physical_evidence_desc, draft_saved_at)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1,  d.getDisputeId());
            ps.setString(2,  d.getPenaltyId());
            ps.setString(3,  d.getAgreementId());
            ps.setString(4,  d.getCustomerId());
            ps.setString(5,  d.getStatus().name());
            ps.setString(6,  d.getDescription());
            ps.setString(7,  String.join(",", d.getEvidenceUrls()));
            ps.setString(8,  d.getSubmittedAt()  != null ? d.getSubmittedAt().toString()  : null);
            ps.setString(9,  d.getResolvedAt()   != null ? d.getResolvedAt().toString()   : null);
            ps.setString(10, d.getResolutionNote());
            ps.setInt(11,    d.isPhysicalEvidencePending() ? 1 : 0);
            ps.setString(12, d.getPhysicalEvidenceDescription());
            ps.setString(13, d.getDraftSavedAt() != null ? d.getDraftSavedAt().toString() : null);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(DamageDispute d) throws SQLException {
        String sql = """
            UPDATE damage_disputes SET status=?, description=?, evidence_urls=?,
            submitted_at=?, resolved_at=?, resolution_note=?,
            physical_evidence_pending=?, physical_evidence_desc=?, draft_saved_at=?
            WHERE dispute_id=?
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1,  d.getStatus().name());
            ps.setString(2,  d.getDescription());
            ps.setString(3,  String.join(",", d.getEvidenceUrls()));
            ps.setString(4,  d.getSubmittedAt()  != null ? d.getSubmittedAt().toString()  : null);
            ps.setString(5,  d.getResolvedAt()   != null ? d.getResolvedAt().toString()   : null);
            ps.setString(6,  d.getResolutionNote());
            ps.setInt(7,     d.isPhysicalEvidencePending() ? 1 : 0);
            ps.setString(8,  d.getPhysicalEvidenceDescription());
            ps.setString(9,  d.getDraftSavedAt() != null ? d.getDraftSavedAt().toString() : null);
            ps.setString(10, d.getDisputeId());
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<DamageDispute> findById(String id) throws SQLException {
        String sql = "SELECT * FROM damage_disputes WHERE dispute_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public Optional<DamageDispute> findByPenalty(String penaltyId) throws SQLException {
        String sql = "SELECT * FROM damage_disputes WHERE penalty_id = ? ORDER BY draft_saved_at DESC LIMIT 1";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, penaltyId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public List<DamageDispute> findByCustomer(String customerId) throws SQLException {
        List<DamageDispute> result = new ArrayList<>();
        String sql = "SELECT * FROM damage_disputes WHERE customer_id=? ORDER BY draft_saved_at DESC";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    public List<DamageDispute> findAll() throws SQLException {
        List<DamageDispute> result = new ArrayList<>();
        String sql = "SELECT * FROM damage_disputes ORDER BY draft_saved_at DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    private DamageDispute mapRow(ResultSet rs) throws SQLException {
        DamageDispute d = new DamageDispute();
        d.setDisputeId(rs.getString("dispute_id"));
        d.setPenaltyId(rs.getString("penalty_id"));
        d.setAgreementId(rs.getString("agreement_id"));
        d.setCustomerId(rs.getString("customer_id"));
        d.setStatus(DamageDispute.DisputeStatus.valueOf(rs.getString("status")));
        d.setDescription(rs.getString("description"));
        String eu = rs.getString("evidence_urls");
        if (eu != null && !eu.isBlank())
            for (String u : eu.split(",")) d.getEvidenceUrls().add(u.trim());
        String sa = rs.getString("submitted_at");
        if (sa != null) d.setSubmittedAt(LocalDateTime.parse(sa));
        String ra = rs.getString("resolved_at");
        if (ra != null) d.setResolvedAt(LocalDateTime.parse(ra));
        d.setResolutionNote(rs.getString("resolution_note"));
        d.setPhysicalEvidencePending(rs.getInt("physical_evidence_pending") == 1);
        d.setPhysicalEvidenceDescription(rs.getString("physical_evidence_desc"));
        String dsa = rs.getString("draft_saved_at");
        if (dsa != null) d.setDraftSavedAt(LocalDateTime.parse(dsa));
        return d;
    }
}