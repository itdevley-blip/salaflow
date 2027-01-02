package com.salaflow.access;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

import javax.sql.DataSource;

/** Decisions apply only to this request. Never cache them in the identity session. */
public final class SchoolAccess {
    private static final String EVIDENCE = """
            SELECT p.role_name, t.kind, a.subject IS NOT NULL AS assigned, t.eligible,
                   l.subject = m.subject AS owner, t.student_released,
                   g.active AS linked, t.guardian_released
              FROM school_access.membership m
              JOIN school_access.permission p ON p.school_id = m.school_id AND p.subject = m.subject
              JOIN school_access.target t ON t.school_id = m.school_id AND t.id = ?
              LEFT JOIN school_access.learner l ON l.school_id = t.school_id AND l.id = t.learner_id
              LEFT JOIN school_access.assignment a
                ON a.school_id = t.school_id AND a.target_id = t.id AND a.subject = m.subject
              LEFT JOIN school_access.guardian_link g
                ON g.school_id = t.school_id AND g.learner_id = l.id AND g.subject = m.subject
             WHERE m.school_id = ? AND m.subject = ? AND m.active AND p.action = ?
            """;

    private final DataSource pool;

    SchoolAccess(DataSource pool) {
        this.pool = pool;
    }

    public boolean mayProvision(UUID subject) throws SQLException {
        try (var db = pool.getConnection();
                var query = db.prepareStatement("SELECT enabled FROM school_access.provisioner WHERE subject = ?")) {
            query.setObject(1, subject);
            try (var rows = query.executeQuery()) {
                return rows.next() && rows.getBoolean(1);
            }
        }
    }

    public boolean permits(UUID subject, UUID school, SchoolAction action, UUID target) throws SQLException {
        try (var db = pool.getConnection()) {
            db.setAutoCommit(false);
            try {
                try (var scope = db.prepareStatement("SELECT set_config('salaflow.school_id', ?, true)")) {
                    scope.setString(1, school.toString());
                    scope.execute();
                }
                return check(db, subject, school, action, target);
            } finally {
                // Read-only decision. Discard the transaction-local setting even on denial or failure.
                db.rollback();
            }
        }
    }

    private boolean check(Connection db, UUID subject, UUID school, SchoolAction action, UUID target)
            throws SQLException {
        try (var query = db.prepareStatement(EVIDENCE)) {
            query.setObject(1, target);
            query.setObject(2, school);
            query.setObject(3, subject);
            query.setString(4, action.name());
            try (var rows = query.executeQuery()) {
                while (rows.next()) {
                    var facts = new SchoolAction.Evidence(rows.getString("role_name"), rows.getString("kind"),
                            rows.getBoolean("assigned"), rows.getBoolean("eligible"), rows.getBoolean("owner"),
                            rows.getBoolean("student_released"), rows.getBoolean("linked"),
                            rows.getBoolean("guardian_released"));
                    if (action.permits(facts)) {
                        return true;
                    }
                }
                return false;
            }
        }
    }
}
