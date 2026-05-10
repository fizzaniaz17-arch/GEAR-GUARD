package com.gearguard.dao;

import java.sql.*;

/**
 * Singleton database connection manager for SQLite.
 * Architectural pattern: Singleton (GoF) for single shared connection.
 */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:gearguard.db";
    private static DatabaseConnection instance;
    private Connection connection;

    // ── Private constructor (Singleton) ──────────────────────────────────────
    private DatabaseConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found on classpath: " + e.getMessage());
        }
        this.connection = DriverManager.getConnection(DB_URL);
        this.connection.setAutoCommit(true);

        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA busy_timeout = 5000;");
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA journal_mode = WAL;");
        }
        initSchema();
    }

    // ── Singleton accessor ───────────────────────────────────────────────────
    public static synchronized DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON;");
        }
        return connection;
    }

    // ── Schema Initialization ─────────────────────────────────────────────────
    private void initSchema() throws SQLException {
        connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {

            // ── Customers ──────────────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id        TEXT PRIMARY KEY,
                    name               TEXT NOT NULL,
                    email              TEXT NOT NULL UNIQUE,
                    phone              TEXT,
                    password_hash      TEXT NOT NULL,
                    government_id      TEXT,
                    payment_method     TEXT,
                    payment_token      TEXT,
                    status             TEXT NOT NULL DEFAULT 'ACTIVE',
                    trust_score        INTEGER NOT NULL DEFAULT 100,
                    created_at         TEXT NOT NULL
                )
            """);

            // ── Technical Staff ───────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS technical_staff (
                    staff_id           TEXT PRIMARY KEY,
                    name               TEXT NOT NULL,
                    email              TEXT NOT NULL UNIQUE,
                    password_hash      TEXT NOT NULL,
                    specialization     TEXT,
                    certification_level TEXT,
                    active_inspections INTEGER DEFAULT 0,
                    role               TEXT NOT NULL DEFAULT 'INSPECTOR'
                )
            """);

            // ── Equipment Items ───────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS equipment_items (
                    item_id            TEXT PRIMARY KEY,
                    serial_number      TEXT NOT NULL UNIQUE,
                    name               TEXT NOT NULL,
                    type               TEXT NOT NULL,
                    health_score       INTEGER NOT NULL DEFAULT 100,
                    status             TEXT NOT NULL DEFAULT 'AVAILABLE',
                    market_value       REAL NOT NULL,
                    flight_hours       REAL DEFAULT 0,
                    shutter_count      INTEGER DEFAULT 0,
                    description        TEXT,
                    kit_id             TEXT,
                    last_inspected     TEXT,
                    min_health_threshold INTEGER DEFAULT 40,
                    rental_price_per_day REAL NOT NULL DEFAULT 50.0
                )
            """);

            // ── Rental Agreements ─────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS rental_agreements (
                    agreement_id       TEXT PRIMARY KEY,
                    customer_id        TEXT NOT NULL,
                    start_date         TEXT NOT NULL,
                    end_date           TEXT NOT NULL,
                    status             TEXT NOT NULL DEFAULT 'PENDING_PAYMENT',
                    total_cost         REAL,
                    deposit_amount     REAL,
                    deposit_paid       INTEGER DEFAULT 0,
                    created_at         TEXT NOT NULL,
                    pre_inspection_id  TEXT,
                    return_inspection_id TEXT,
                    buffer_window_id   TEXT,
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
                )
            """);

            // ── Agreement ↔ Equipment ─────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS agreement_equipment (
                    agreement_id       TEXT NOT NULL,
                    item_id            TEXT NOT NULL,
                    PRIMARY KEY (agreement_id, item_id),
                    FOREIGN KEY (agreement_id) REFERENCES rental_agreements(agreement_id),
                    FOREIGN KEY (item_id)      REFERENCES equipment_items(item_id)
                )
            """);

            // ── Availability Buffers ──────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS availability_buffers (
                    buffer_id          TEXT PRIMARY KEY,
                    equipment_item_id  TEXT NOT NULL,
                    agreement_id       TEXT,
                    start_time         TEXT NOT NULL,
                    end_time           TEXT NOT NULL,
                    duration_hours     INTEGER NOT NULL DEFAULT 24,
                    purpose            TEXT NOT NULL DEFAULT 'POST_RENTAL_INSPECTION',
                    FOREIGN KEY (equipment_item_id) REFERENCES equipment_items(item_id)
                )
            """);

            // ── Inspection Records ────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS inspection_records (
                    record_id          TEXT PRIMARY KEY,
                    type               TEXT NOT NULL,
                    agreement_id       TEXT NOT NULL,
                    equipment_item_id  TEXT NOT NULL,
                    performed_by_id    TEXT,
                    date               TEXT NOT NULL,
                    condition_before   TEXT,
                    condition_after    TEXT,
                    health_score_before INTEGER,
                    health_score_after  INTEGER,
                    health_score_delta  INTEGER,
                    notes              TEXT,
                    sign_off_status    TEXT DEFAULT 'PENDING',
                    sign_off_timestamp TEXT,
                    sign_off_metadata  TEXT,
                    damage_detected    INTEGER DEFAULT 0,
                    damage_description TEXT,
                    checklist_json     TEXT,
                    evidence_urls      TEXT,
                    FOREIGN KEY (agreement_id) REFERENCES rental_agreements(agreement_id)
                )
            """);

            // ── Damage Penalties ──────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS damage_penalties (
                    penalty_id         TEXT PRIMARY KEY,
                    agreement_id       TEXT NOT NULL,
                    equipment_item_id  TEXT,
                    damage_type        TEXT,
                    amount             REAL,
                    calculated_at      TEXT,
                    basis              TEXT,
                    penalty_status     TEXT DEFAULT 'PENDING_PAYMENT',
                    is_paid            INTEGER DEFAULT 0,
                    paid_at            TEXT,
                    notes              TEXT,
                    FOREIGN KEY (agreement_id) REFERENCES rental_agreements(agreement_id)
                )
            """);

            // ── Damage Disputes ───────────────────────────────────────────────
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS damage_disputes (
                    dispute_id         TEXT PRIMARY KEY,
                    penalty_id         TEXT NOT NULL,
                    agreement_id       TEXT NOT NULL,
                    customer_id        TEXT NOT NULL,
                    status             TEXT DEFAULT 'DRAFT',
                    description        TEXT,
                    evidence_urls      TEXT,
                    submitted_at       TEXT,
                    resolved_at        TEXT,
                    resolution_note    TEXT,
                    physical_evidence_pending INTEGER DEFAULT 0,
                    physical_evidence_desc TEXT,
                    draft_saved_at     TEXT,
                    FOREIGN KEY (penalty_id)  REFERENCES damage_penalties(penalty_id),
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
                )
            """);

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }

        seedDemoData();
    }

    // ── Seed demo data so the app has content on first launch ─────────────────
    private void seedDemoData() throws SQLException {
        // Check if already seeded
        try (Statement check = connection.createStatement()) {
            ResultSet rs = check.executeQuery("SELECT COUNT(*) FROM technical_staff");
            if (rs.next() && rs.getInt(1) > 0) return;
        }

        connection.setAutoCommit(false);
        try (Statement stmt = connection.createStatement()) {

            // BCrypt hash of "admin123" — verified correct
            String adminHash = "$2a$10$j2YaL2pbfHvGFHs1esT6jewgAjjnDGDv4L/CtzfjVOgAhKmHQEpQG";

            stmt.execute("INSERT OR IGNORE INTO technical_staff VALUES " +
                    "('STAFF001','Alex Torres','admin@gearguard.com','" + adminHash + "'," +
                    "'Drones & Cameras','Level-3',0,'SHOP_OWNER')");
            stmt.execute("INSERT OR IGNORE INTO technical_staff VALUES " +
                    "('STAFF002','Jamie Lee','inspector@gearguard.com','" + adminHash + "'," +
                    "'Camera Systems','Level-2',0,'INSPECTOR')");

            stmt.execute("INSERT OR IGNORE INTO equipment_items VALUES " +
                    "('ITEM001','SN-DJI-001','DJI Mavic 3 Pro','DRONE',85,'AVAILABLE'," +
                    "2800.00,47.5,0,'Professional 4K drone with Hasselblad camera'," +
                    "NULL,'2025-03-01T00:00',40,120.0)");
            stmt.execute("INSERT OR IGNORE INTO equipment_items VALUES " +
                    "('ITEM002','SN-SONY-001','Sony A7R V','CAMERA',92,'AVAILABLE'," +
                    "3900.00,0,12500,'61MP full-frame mirrorless camera'," +
                    "NULL,'2025-03-05T00:00',40,80.0)");
            stmt.execute("INSERT OR IGNORE INTO equipment_items VALUES " +
                    "('ITEM003','SN-SONY-002','Sony FE 24-70mm f/2.8 GM','LENS',95,'AVAILABLE'," +
                    "2200.00,0,0,'Pro-grade standard zoom lens'," +
                    "NULL,'2025-03-05T00:00',40,45.0)");
            stmt.execute("INSERT OR IGNORE INTO equipment_items VALUES " +
                    "('ITEM004','SN-DJI-002','DJI Air 3','DRONE',78,'AVAILABLE'," +
                    "1100.00,82.0,0,'Compact dual-camera drone'," +
                    "NULL,'2025-02-20T00:00',40,65.0)");
            stmt.execute("INSERT OR IGNORE INTO equipment_items VALUES " +
                    "('ITEM005','SN-CANON-001','Canon EOS R5','CAMERA',88,'AVAILABLE'," +
                    "3800.00,0,45200,'45MP cinema-grade mirrorless camera'," +
                    "NULL,'2025-02-28T00:00',40,90.0)");
            stmt.execute("INSERT OR IGNORE INTO equipment_items VALUES " +
                    "('ITEM006','SN-GIMBAL-001','DJI RS3 Pro Gimbal','GIMBAL',90,'AVAILABLE'," +
                    "499.00,0,0,'3-axis professional stabilizer'," +
                    "NULL,'2025-03-10T00:00',40,30.0)");

            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}