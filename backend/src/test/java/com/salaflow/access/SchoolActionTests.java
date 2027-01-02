package com.salaflow.access;

import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchoolActionTests {
    @ParameterizedTest
    @CsvSource({
        "MANAGE_SETTINGS, ADMIN, SETTINGS",
        "MANAGE_STAFF, ADMIN, STAFF",
        "MANAGE_ENROLLMENT, ADMIN, ENROLLMENT",
        "REVIEW_ATTENDANCE, PRINCIPAL, ATTENDANCE_SUMMARY",
        "REVIEW_OUTCOMES, PRINCIPAL, OUTCOMES_SUMMARY",
        "RECORD_ATTENDANCE, TEACHER, ATTENDANCE",
        "RECORD_MARK, TEACHER, MARK",
        "READ_OWN, STUDENT, PROGRESS",
        "READ_LINKED, GUARDIAN, PROGRESS"
    })
    void onlyDesignatedRoleAndTargetCanExerciseGrant(SchoolAction action, String required, String target) {
        for (String role : List.of("ADMIN", "TEACHER", "PRINCIPAL", "STUDENT", "GUARDIAN", "PLATFORM", "UNKNOWN")) {
            var facts = new SchoolAction.Evidence(role, target, true, true, true, true, true, true);
            assertEquals(required.equals(role), action.permits(facts), role);
        }
        var wrong = new SchoolAction.Evidence(required, "OTHER", true, true, true, true, true, true);
        assertFalse(action.permits(wrong));
    }

    @ParameterizedTest
    @CsvSource({"RECORD_ATTENDANCE, ATTENDANCE", "RECORD_MARK, MARK"})
    void bothAssignmentAndEligibilityRequired(SchoolAction action, String kind) {
        assertFalse(action.permits(new SchoolAction.Evidence("TEACHER", kind, true, false, true, true, true, true)));
        assertFalse(action.permits(new SchoolAction.Evidence("TEACHER", kind, false, true, true, true, true, true)));
        assertTrue(action.permits(new SchoolAction.Evidence("TEACHER", kind, true, true, false, false, false, false)));
    }
}
