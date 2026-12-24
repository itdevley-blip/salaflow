# Product requirements

## Purpose and release boundary

SalaFlow is a proposed educational SaaS platform for Cambodian schools and educational institutions. It combines a School Management System (SMS), Student Information System (SIS), Learning Management System (LMS) and interactive teaching tools. The first release should let a school maintain an enrollment record from registration through attendance, marks and a report card.

Khmer and English are primary languages. The product must be accessible, responsive, secure, maintainable and extensible. All capabilities below are requirements or proposals for review. None are live.

## Users and access needs

These are intended responsibilities. The exact grants, membership lifecycle and platform access policy remain open in the [decision register](DECISIONS.md). The backend must verify school membership, permitted action and resource scope on each protected request.

| Role | Intended responsibility | Access boundary |
| --- | --- | --- |
| Platform Super Admin | Manage platform operations and school provisioning | Platform duties confer no automatic access to a school's student records. |
| School Administrator | Maintain school settings, staff and enrollment | Only authorized schools and delegated administration actions. |
| Principal | Review school attendance and academic outcomes | School-level oversight requires an explicit grant. |
| Teacher | Record attendance and marks | Only assigned classes, subjects and eligible students. |
| Student | Consult personal academic information | Own records released for student viewing. |
| Parent / Guardian | Follow a child's progress | Only linked students and information approved for guardian access. |

## Module scope

| Module | Proposed MVP or later delivery |
| --- | --- |
| 1. Authentication and User Management | MVP sign-in, sign-out, authorization and school memberships. |
| 2. School Management | MVP school settings and multi-tenancy with isolated school data. |
| 3. Teacher Management | MVP teacher profiles and teaching assignments. |
| 4. Student Management | MVP student profiles and student enrollment in a school and class. |
| 5. Academic Management | MVP academic years and semesters, classrooms and subjects. Advanced timetable planning comes later. |
| 6. Attendance Management | MVP student attendance for an eligible class roster, including authorized corrections. |
| 7. Examination and Gradebook | MVP examinations, marks and student report cards tied to academic periods. |
| 8. Learning Management | Later LMS learning materials and activities. |
| 9. Reports and Analytics | MVP basic dashboard with school-scoped attendance and grade summaries backed by recorded data. |
| 10. Interactive Teaching Tools | Later random student selection, random group generation, classroom timers, quizzes and whiteboard. Future 2D/3D geometry tools follow separate review. |
| 11. Future Intelligent Features | Later AI features require separate privacy, safety and usefulness review. |

The MVP includes Khmer and English localization across all included workflows. LMS, advanced timetable, interactive teaching tools, AI, mobile applications and billing are outside the MVP. The [roadmap](ROADMAP.md) places expansion after the pilot.

## Proposed MVP acceptance scenarios

1. A user with two authorized school memberships selects one school. Lists, counts and report cards reflect that school alone. A user without membership cannot obtain those records by changing an identifier.
2. A school administrator sets up an academic year, semester, classroom and subject, assigns a teacher and enrolls a student. The student's eligibility follows that enrollment.
3. The assigned teacher records attendance. A teacher without the assignment cannot change the same roster. A permitted correction leaves an audit trail.
4. An authorized teacher records an examination mark. The report card reflects the correct student, subject and period under approved grading rules. Missing marks remain distinguishable from zero.
5. Users can complete their authorized tasks in both languages with a keyboard and on a small screen. A dashboard with no recorded attendance communicates that absence of data.

The [testing plan](TESTING.md) translates these scenarios into review evidence. Grading, publication and guardian visibility rules must be settled before accepting the corresponding workflows.
