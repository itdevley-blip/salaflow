-- Disposable test database only. IDs 1/2 are schools, 11/12 are unrelated learners.
SET search_path = school_access, pg_catalog;
SET plpgsql.check_asserts = on;
CREATE FUNCTION pg_temp.id(n integer) RETURNS uuid LANGUAGE sql IMMUTABLE
    AS $$ SELECT lpad(to_hex(n), 32, '0')::uuid $$;

INSERT INTO membership VALUES
    (pg_temp.id(1), :'actor', true), (pg_temp.id(1), pg_temp.id(99), true),
    (pg_temp.id(2), :'actor', true);
INSERT INTO permission VALUES
    (pg_temp.id(1), :'actor', 'TEACHER','RECORD_ATTENDANCE'),
    (pg_temp.id(1), :'actor', 'TEACHER','RECORD_MARK'),
    (pg_temp.id(1), :'actor', 'GUARDIAN','READ_LINKED'),
    (pg_temp.id(1), :'actor', 'ADMIN','MANAGE_SETTINGS'),
    (pg_temp.id(1), :'actor', 'PRINCIPAL','REVIEW_OUTCOMES'),
    (pg_temp.id(1), :'actor', 'ADMIN','REVIEW_ATTENDANCE'),
    (pg_temp.id(2), :'actor', 'STUDENT','READ_OWN');
INSERT INTO learner VALUES
    (pg_temp.id(1), pg_temp.id(11), NULL), (pg_temp.id(1), pg_temp.id(12), NULL),
    (pg_temp.id(2), pg_temp.id(21), :'actor'), (pg_temp.id(2), pg_temp.id(22), NULL);
INSERT INTO guardian_link VALUES (pg_temp.id(1), :'actor', pg_temp.id(11), true);
INSERT INTO target VALUES
    (pg_temp.id(1), pg_temp.id(30), 'ATTENDANCE', pg_temp.id(11), true, false, false),
    (pg_temp.id(1), pg_temp.id(31), 'ATTENDANCE', pg_temp.id(12), true, false, false),
    (pg_temp.id(1), pg_temp.id(32), 'MARK', pg_temp.id(11), false, false, false),
    (pg_temp.id(1), pg_temp.id(33), 'MARK', pg_temp.id(11), true, false, false),
    (pg_temp.id(1), pg_temp.id(34), 'PROGRESS', pg_temp.id(11), false, false, true),
    (pg_temp.id(1), pg_temp.id(35), 'PROGRESS', pg_temp.id(12), false, false, true),
    (pg_temp.id(1), pg_temp.id(36), 'PROGRESS', pg_temp.id(11), false, true, false),
    (pg_temp.id(2), pg_temp.id(30), 'ATTENDANCE', pg_temp.id(21), true, false, false),
    (pg_temp.id(2), pg_temp.id(40), 'PROGRESS', pg_temp.id(21), false, true, false),
    (pg_temp.id(2), pg_temp.id(41), 'PROGRESS', pg_temp.id(22), false, true, false),
    (pg_temp.id(2), pg_temp.id(42), 'PROGRESS', pg_temp.id(21), false, false, true);
INSERT INTO target (school_id, id, kind) VALUES
    (pg_temp.id(1), pg_temp.id(50), 'SETTINGS'), (pg_temp.id(1), pg_temp.id(51), 'STAFF'),
    (pg_temp.id(1), pg_temp.id(52), 'OUTCOMES_SUMMARY'), (pg_temp.id(1), pg_temp.id(53), 'ATTENDANCE_SUMMARY');
INSERT INTO assignment VALUES
    (pg_temp.id(1), :'actor', pg_temp.id(30)), (pg_temp.id(1), pg_temp.id(99), pg_temp.id(31)),
    (pg_temp.id(1), :'actor', pg_temp.id(32)), (pg_temp.id(1), :'actor', pg_temp.id(33));

-- Same physical connection, no bypass or ownership. No tenant filter in these reads.
SET ROLE sf_access;
DO $$
BEGIN
    ASSERT NOT EXISTS (SELECT FROM membership), 'missing context';
    ASSERT NOT has_table_privilege(current_user, 'target', 'UPDATE');
    ASSERT (SELECT count(*) FROM pg_class WHERE relnamespace = 'school_access'::regnamespace
            AND relkind = 'r' AND relrowsecurity AND relforcerowsecurity) = 6;
END $$;
BEGIN;
SELECT set_config('salaflow.school_id', pg_temp.id(1)::text, true);
DO $$
BEGIN
    ASSERT (SELECT count(*) FROM membership) = 2;
    ASSERT (SELECT count(*) FROM target) = 11;
    ASSERT NOT EXISTS (SELECT FROM learner WHERE school_id <> pg_temp.id(1));
END $$;
COMMIT;
DO $$ BEGIN ASSERT NOT EXISTS (SELECT FROM target), 'context persisted after commit'; END $$;
BEGIN;
SELECT set_config('salaflow.school_id', pg_temp.id(2)::text, true);
DO $$
BEGIN
    ASSERT (SELECT count(*) FROM target) = 4;
    ASSERT NOT EXISTS (SELECT FROM assignment);
    ASSERT NOT EXISTS (SELECT FROM guardian_link);
    ASSERT NOT EXISTS (SELECT FROM permission WHERE role_name <> 'STUDENT');
END $$;
ROLLBACK;
DO $$ BEGIN ASSERT NOT EXISTS (SELECT FROM target), 'context persisted after rollback'; END $$;
RESET ROLE;

-- Evaluate WITH CHECK with a separate writer. No additional API privileges.
BEGIN;
CREATE ROLE sf_writer NOLOGIN NOBYPASSRLS;
GRANT USAGE ON SCHEMA school_access TO sf_writer;
GRANT SELECT, INSERT, UPDATE, DELETE ON target TO sf_writer;
SET LOCAL ROLE sf_writer;
DO $$
BEGIN
    BEGIN
        INSERT INTO target(school_id,id,kind) VALUES (pg_temp.id(1),pg_temp.id(60),'STAFF');
        RAISE EXCEPTION 'unscoped insert';
    EXCEPTION WHEN insufficient_privilege THEN NULL;
    END;
    PERFORM set_config('salaflow.school_id',pg_temp.id(1)::text,true);
    INSERT INTO target(school_id,id,kind) VALUES (pg_temp.id(1),pg_temp.id(60),'STAFF');
    UPDATE target SET eligible = false WHERE school_id = pg_temp.id(2);
    ASSERT NOT FOUND;
    DELETE FROM target WHERE school_id = pg_temp.id(2);
    ASSERT NOT FOUND;
    BEGIN
        UPDATE target SET school_id = pg_temp.id(2) WHERE id = pg_temp.id(60);
        RAISE EXCEPTION 'tenant move';
    EXCEPTION WHEN insufficient_privilege THEN NULL;
    END;
    BEGIN
        INSERT INTO target(school_id,id,kind) VALUES (pg_temp.id(2),pg_temp.id(61),'STAFF');
        RAISE EXCEPTION 'cross-school insert';
    EXCEPTION WHEN insufficient_privilege THEN NULL;
    END;
    BEGIN
        UPDATE target SET learner_id = pg_temp.id(21) WHERE id = pg_temp.id(30);
        RAISE EXCEPTION 'cross-school foreign key';
    EXCEPTION WHEN foreign_key_violation THEN NULL;
    END;
    ASSERT (SELECT learner_id = pg_temp.id(11) FROM target WHERE id = pg_temp.id(30));
END $$;
ROLLBACK;
DO $$ BEGIN
    ASSERT NOT EXISTS (SELECT FROM target WHERE id = pg_temp.id(60));
    ASSERT (SELECT count(*) FROM target WHERE school_id = pg_temp.id(2)) = 4;
    ASSERT (SELECT eligible FROM target WHERE school_id = pg_temp.id(2) AND id = pg_temp.id(30));
END $$;
