package com.salaflow.access;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import javax.sql.DataSource;

/** Decisions apply only to this request. Never cache them in the identity session. */
public final class SchoolAccess {
    private static final String EVIDENCE = """
            SELECT p.action, p.role_name, t.kind, a.subject IS NOT NULL AS assigned, t.eligible,
                   l.subject = m.subject AS owner, t.student_released,
                   g.active AS linked, t.guardian_released
              FROM school_access.membership m
              LEFT JOIN school_access.permission p ON p.school_id = m.school_id AND p.subject = m.subject
              LEFT JOIN school_access.target t ON t.school_id = m.school_id
              LEFT JOIN school_access.learner l ON l.school_id = t.school_id AND l.id = t.learner_id
              LEFT JOIN school_access.assignment a
                ON a.school_id = t.school_id AND a.target_id = t.id AND a.subject = m.subject
              LEFT JOIN school_access.guardian_link g
                ON g.school_id = t.school_id AND g.learner_id = l.id AND g.subject = m.subject
             WHERE m.school_id = ? AND m.subject = ? AND m.active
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

    public boolean activeMember(UUID subject, UUID school) throws SQLException {
        return scoped(school, db -> {
            try (var query = db.prepareStatement(
                    "SELECT 1 FROM school_access.membership WHERE school_id = ? AND subject = ? AND active")) {
                query.setObject(1, school);
                query.setObject(2, subject);
                try (var rows = query.executeQuery()) {
                    return rows.next();
                }
            }
        });
    }

    public boolean permits(UUID subject, UUID school, SchoolAction action, UUID target) throws SQLException {
        return scoped(school, db -> evaluate(db, subject, school, action, target)).orElse(Set.of()).contains(action);
    }

    /** Absence means no active membership. An empty set is an active member without usable grants. */
    public Optional<Set<SchoolAction>> navigation(UUID subject, UUID school) throws SQLException {
        return scoped(school, db -> evaluate(db, subject, school, null, null));
    }

    private Optional<Set<SchoolAction>> evaluate(Connection db, UUID subject, UUID school,
            SchoolAction action, UUID target) throws SQLException {
        String sql = action == null ? EVIDENCE : EVIDENCE + " AND p.action = ? AND t.id = ?";
        try (var query = db.prepareStatement(sql)) {
            query.setObject(1, school);
            query.setObject(2, subject);
            if (action != null) {
                query.setString(3, action.name());
                query.setObject(4, target);
            }
            try (var rows = query.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                var allowed = EnumSet.noneOf(SchoolAction.class);
                do {
                    if (rows.getString("action") == null || rows.getString("kind") == null) {
                        continue;
                    }
                    var candidate = SchoolAction.valueOf(rows.getString("action"));
                    var facts = new SchoolAction.Evidence(rows.getString("role_name"), rows.getString("kind"),
                            rows.getBoolean("assigned"), rows.getBoolean("eligible"), rows.getBoolean("owner"),
                            rows.getBoolean("student_released"), rows.getBoolean("linked"),
                            rows.getBoolean("guardian_released"));
                    if (candidate.permits(facts)) {
                        allowed.add(candidate);
                    }
                } while (rows.next());
                return Optional.of(Set.copyOf(allowed));
            }
        }
    }

    @FunctionalInterface
    private interface Read<T> {
        T run(Connection db) throws SQLException;
    }

    private <T> T scoped(UUID school, Read<T> read) throws SQLException {
        try (var db = pool.getConnection()) {
            db.setAutoCommit(false);
            try {
                try (var scope = db.prepareStatement("SELECT set_config('salaflow.school_id', ?, true)")) {
                    scope.setString(1, school.toString());
                    scope.execute();
                }
                return read.run(db);
            } finally {
                db.rollback();
            }
        }
    }
}
