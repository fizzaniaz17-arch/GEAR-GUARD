package com.gearguard.dao;

import com.gearguard.model.InspectionRecord;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for InspectionRecord entity (both pre-rental and return inspections).
 */
public class InspectionDAO {

    private final DatabaseConnection db;

    public InspectionDAO() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    public boolean save(InspectionRecord r) throws SQLException {
        String sql = """
            INSERT INTO inspection_records
            (record_id, type, agreement_id, equipment_item_id, performed_by_id,
             date, condition_before, condition_after, health_score_before,
             health_score_after, health_score_delta, notes, sign_off_status,
             sign_off_timestamp, sign_off_metadata, damage_detected,
             damage_description, checklist_json, evidence_urls)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1,  r.getRecordId());
            ps.setString(2,  r.getType().name());
            ps.setString(3,  r.getAgreementId());
            ps.setString(4,  r.getEquipmentItemId());
            ps.setString(5,  r.getPerformedById());
            ps.setString(6,  r.getDate().toString());
            ps.setString(7,  r.getConditionBefore());
            ps.setString(8,  r.getConditionAfter());
            ps.setInt(9,     r.getHealthScoreBefore());
            ps.setInt(10,    r.getHealthScoreAfter());
            ps.setInt(11,    r.getHealthScoreDelta());
            ps.setString(12, r.getNotes());
            ps.setString(13, r.getSignOffStatus().name());
            ps.setString(14, r.getSignOffTimestamp() != null ? r.getSignOffTimestamp().toString() : null);
            ps.setString(15, r.getSignOffMetadata());
            ps.setInt(16,    r.isDamageDetected() ? 1 : 0);
            ps.setString(17, r.getDamageDescription());
            ps.setString(18, checklistToJson(r));
            ps.setString(19, String.join(",", r.getEvidenceUrls()));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(InspectionRecord r) throws SQLException {
        String sql = """
            UPDATE inspection_records SET
            condition_after=?, health_score_after=?, health_score_delta=?, notes=?,
            sign_off_status=?, sign_off_timestamp=?, sign_off_metadata=?,
            damage_detected=?, damage_description=?, checklist_json=?, evidence_urls=?
            WHERE record_id=?
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1,  r.getConditionAfter());
            ps.setInt(2,     r.getHealthScoreAfter());
            ps.setInt(3,     r.getHealthScoreDelta());
            ps.setString(4,  r.getNotes());
            ps.setString(5,  r.getSignOffStatus().name());
            ps.setString(6,  r.getSignOffTimestamp() != null ? r.getSignOffTimestamp().toString() : null);
            ps.setString(7,  r.getSignOffMetadata());
            ps.setInt(8,     r.isDamageDetected() ? 1 : 0);
            ps.setString(9,  r.getDamageDescription());
            ps.setString(10, checklistToJson(r));
            ps.setString(11, String.join(",", r.getEvidenceUrls()));
            ps.setString(12, r.getRecordId());
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<InspectionRecord> findById(String id) throws SQLException {
        String sql = "SELECT * FROM inspection_records WHERE record_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public List<InspectionRecord> findByAgreement(String agreementId) throws SQLException {
        List<InspectionRecord> result = new ArrayList<>();
        String sql = "SELECT * FROM inspection_records WHERE agreement_id=? ORDER BY date DESC";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, agreementId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private String checklistToJson(InspectionRecord r) {
        if (r.getChecklist() == null || r.getChecklist().isEmpty()) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < r.getChecklist().size(); i++) {
            InspectionRecord.ChecklistItem c = r.getChecklist().get(i);
            if (i > 0) sb.append(",");
            sb.append("{\"label\":\"").append(esc(c.getItemLabel()))
                    .append("\",\"result\":\"").append(esc(c.getResult()))
                    .append("\",\"note\":\"").append(esc(c.getNote()))
                    .append("\",\"automated\":").append(c.isAutomated()).append("}");
        }
        return sb.append("]").toString();
    }

    private String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private InspectionRecord mapRow(ResultSet rs) throws SQLException {
        InspectionRecord r = new InspectionRecord();
        r.setRecordId(rs.getString("record_id"));
        r.setType(InspectionRecord.InspectionType.valueOf(rs.getString("type")));
        r.setAgreementId(rs.getString("agreement_id"));
        r.setEquipmentItemId(rs.getString("equipment_item_id"));
        r.setPerformedById(rs.getString("performed_by_id"));
        r.setDate(LocalDateTime.parse(rs.getString("date")));
        r.setConditionBefore(rs.getString("condition_before"));
        r.setConditionAfter(rs.getString("condition_after"));
        r.setHealthScoreBefore(rs.getInt("health_score_before"));
        r.setHealthScoreAfter(rs.getInt("health_score_after"));
        r.setHealthScoreDelta(rs.getInt("health_score_delta"));
        r.setNotes(rs.getString("notes"));
        String sos = rs.getString("sign_off_status");
        r.setSignOffStatus(sos != null
                ? InspectionRecord.SignOffStatus.valueOf(sos)
                : InspectionRecord.SignOffStatus.PENDING);
        String sot = rs.getString("sign_off_timestamp");
        if (sot != null) r.setSignOffTimestamp(LocalDateTime.parse(sot));
        r.setSignOffMetadata(rs.getString("sign_off_metadata"));
        r.setDamageDetected(rs.getInt("damage_detected") == 1);
        r.setDamageDescription(rs.getString("damage_description"));
        String eu = rs.getString("evidence_urls");
        if (eu != null && !eu.isBlank())
            for (String url : eu.split(",")) r.getEvidenceUrls().add(url.trim());
        return r;
    }
}