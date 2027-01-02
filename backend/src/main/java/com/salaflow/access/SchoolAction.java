package com.salaflow.access;

/** A role limits which explicit grants can be used. It never grants access by itself. */
public enum SchoolAction {
    MANAGE_SETTINGS("ADMIN", "SETTINGS"),
    MANAGE_STAFF("ADMIN", "STAFF"),
    MANAGE_ENROLLMENT("ADMIN", "ENROLLMENT"),
    REVIEW_ATTENDANCE("PRINCIPAL", "ATTENDANCE_SUMMARY"),
    REVIEW_OUTCOMES("PRINCIPAL", "OUTCOMES_SUMMARY"),
    RECORD_ATTENDANCE("TEACHER", "ATTENDANCE"),
    RECORD_MARK("TEACHER", "MARK"),
    READ_OWN("STUDENT", "PROGRESS"),
    READ_LINKED("GUARDIAN", "PROGRESS");

    private final String role;
    private final String kind;

    SchoolAction(String role, String kind) {
        this.role = role;
        this.kind = kind;
    }

    record Evidence(String role, String kind, boolean assigned, boolean eligible,
                    boolean owner, boolean studentReleased, boolean linked, boolean guardianReleased) {
    }

    boolean permits(Evidence facts) {
        if (!role.equals(facts.role()) || !kind.equals(facts.kind())) {
            return false;
        }
        return switch (this) {
            case MANAGE_SETTINGS, MANAGE_STAFF, MANAGE_ENROLLMENT, REVIEW_ATTENDANCE, REVIEW_OUTCOMES -> true;
            case RECORD_ATTENDANCE, RECORD_MARK -> facts.assigned() && facts.eligible();
            case READ_OWN -> facts.owner() && facts.studentReleased();
            case READ_LINKED -> facts.linked() && facts.guardianReleased();
        };
    }
}
