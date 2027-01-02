package com.salaflow.auth;

import java.util.Set;

import com.salaflow.access.SchoolAction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardControllerTests {
    @Test
    void noImplicitLinksFromUnrelatedActions() {
        assertEquals(Set.of(), DashboardController.links(Set.of()));
        assertEquals(Set.of(), DashboardController.links(Set.of(
                SchoolAction.MANAGE_SETTINGS, SchoolAction.RECORD_MARK)));
        assertEquals(Set.of("students", "classes"),
                DashboardController.links(Set.of(SchoolAction.MANAGE_ENROLLMENT)));
        assertEquals(Set.of("teachers"), DashboardController.links(Set.of(SchoolAction.MANAGE_STAFF)));
    }

    @Test
    void navigationHintsDoNotIdentifyLearnersOrDuplicateSections() {
        assertEquals(Set.of("attendance", "reports"), DashboardController.links(Set.of(
                SchoolAction.RECORD_ATTENDANCE, SchoolAction.REVIEW_ATTENDANCE,
                SchoolAction.READ_OWN, SchoolAction.READ_LINKED, SchoolAction.REVIEW_OUTCOMES)));
    }
}
