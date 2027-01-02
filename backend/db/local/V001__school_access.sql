-- Empty local database only. Run as bootstrap administrator, never as the API.
BEGIN;
CREATE ROLE sf_access LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT NOBYPASSRLS;
CREATE SCHEMA school_access;
SET LOCAL search_path = school_access, pg_catalog;

-- Global provisioning authority cannot be joined to a school grant.
CREATE TABLE provisioner (
    subject uuid PRIMARY KEY,
    enabled boolean NOT NULL DEFAULT false
);
CREATE TABLE membership (
    school_id uuid NOT NULL,
    subject uuid NOT NULL,
    active boolean NOT NULL DEFAULT false,
    PRIMARY KEY (school_id, subject)
);
CREATE TABLE permission (
    school_id uuid NOT NULL,
    subject uuid NOT NULL,
    role_name text NOT NULL CHECK (role_name IN ('ADMIN','PRINCIPAL','TEACHER','STUDENT','GUARDIAN')),
    action text NOT NULL CHECK (action IN ('MANAGE_SETTINGS','MANAGE_STAFF','MANAGE_ENROLLMENT',
        'REVIEW_ATTENDANCE','REVIEW_OUTCOMES','RECORD_ATTENDANCE','RECORD_MARK','READ_OWN','READ_LINKED')),
    PRIMARY KEY (school_id, subject, role_name, action),
    FOREIGN KEY (school_id, subject) REFERENCES membership ON DELETE CASCADE
);
-- A learner need not have an account. Guardian authority is independent of ownership.
CREATE TABLE learner (
    school_id uuid NOT NULL,
    id uuid NOT NULL,
    subject uuid,
    PRIMARY KEY (school_id, id),
    UNIQUE (school_id, subject),
    FOREIGN KEY (school_id, subject) REFERENCES membership
);
CREATE TABLE guardian_link (
    school_id uuid NOT NULL,
    subject uuid NOT NULL,
    learner_id uuid NOT NULL,
    active boolean NOT NULL DEFAULT false,
    PRIMARY KEY (school_id, subject, learner_id),
    FOREIGN KEY (school_id, subject) REFERENCES membership ON DELETE CASCADE,
    FOREIGN KEY (school_id, learner_id) REFERENCES learner
);
-- Authorization metadata only. A teaching target represents one exact instructional
-- scope and enrollment. No attendance values, grades or publication rules here.
CREATE TABLE target (
    school_id uuid NOT NULL,
    id uuid NOT NULL,
    kind text NOT NULL CHECK (kind IN ('SETTINGS','STAFF','ENROLLMENT','ATTENDANCE_SUMMARY',
        'OUTCOMES_SUMMARY','ATTENDANCE','MARK','PROGRESS')),
    learner_id uuid,
    eligible boolean NOT NULL DEFAULT false,
    student_released boolean NOT NULL DEFAULT false,
    guardian_released boolean NOT NULL DEFAULT false,
    PRIMARY KEY (school_id, id),
    FOREIGN KEY (school_id, learner_id) REFERENCES learner,
    CHECK ((kind IN ('ATTENDANCE','MARK','PROGRESS')) = (learner_id IS NOT NULL))
);
CREATE TABLE assignment (
    school_id uuid NOT NULL,
    subject uuid NOT NULL,
    target_id uuid NOT NULL,
    PRIMARY KEY (school_id, subject, target_id),
    FOREIGN KEY (school_id, subject) REFERENCES membership ON DELETE CASCADE,
    FOREIGN KEY (school_id, target_id) REFERENCES target
);

-- A missing setting is NULL, a completed SET LOCAL can leave an empty string.
DO $$
DECLARE t text;
BEGIN
    FOREACH t IN ARRAY ARRAY['membership','permission','learner','guardian_link','target','assignment']
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', t);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', t);
        EXECUTE format($policy$
            CREATE POLICY tenant ON %I
            USING (school_id = nullif(current_setting('salaflow.school_id', true), '')::uuid)
            WITH CHECK (school_id = nullif(current_setting('salaflow.school_id', true), '')::uuid)
        $policy$, t);
    END LOOP;
END $$;

GRANT USAGE ON SCHEMA school_access TO sf_access;
GRANT SELECT ON provisioner, membership, permission, learner, guardian_link, target, assignment TO sf_access;
COMMIT;
