package com.swe431.registration;

import com.swe431.registration.exception.NotFoundException;
import com.swe431.registration.model.Course;
import com.swe431.registration.model.EnrollmentResult;
import com.swe431.registration.model.Student;
import com.swe431.registration.model.WithdrawalResult;

import java.util.HashMap;
import java.util.Map;

/**
 * Core of the course registration system.
 *
 * <p>Area map:</p>
 * <ul>
 *   <li>Area 1 - {@link Validator} (separate class)</li>
 *   <li>Area 2 - {@link #isEligible(Student, Course)}</li>
 *   <li>Area 3 - capacity and duplicate branches of {@link #enroll(String, String)}</li>
 *   <li>Area 4 - {@link #withdraw(String, String)}</li>
 *   <li>Area 5 - {@link #promoteFromWaitlist(String)}</li>
 * </ul>
 */
public class RegistrationService {

    /** Maximum credits a student may carry in one semester. */
    public static final int MAX_CREDITS_PER_SEMESTER = 21;

    /** Last week in which a withdrawal is accepted. Week 11 is already too late. */
    public static final int WITHDRAWAL_DEADLINE_WEEK = 10;

    private final Map<String, Student> students = new HashMap<>();
    private final Map<String, Course> courses = new HashMap<>();

    /** Current week of the semester. Drives the withdrawal deadline check. */
    private int currentWeek = 1;

    // ------------------------------------------------------------------
    // Setup
    // ------------------------------------------------------------------

    public void registerStudent(Student student) {
        students.put(student.getId(), student);
    }

    public void addCourse(Course course) {
        courses.put(course.getCode(), course);
    }

    public Student getStudent(String studentId) {
        return students.get(studentId);
    }

    public Course getCourse(String courseCode) {
        return courses.get(courseCode);
    }

    public int getCurrentWeek() {
        return currentWeek;
    }

    public void setCurrentWeek(int currentWeek) {
        this.currentWeek = currentWeek;
    }

    private Student findStudent(String studentId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new NotFoundException("No such student: " + studentId);
        }
        return student;
    }

    private Course findCourse(String courseCode) {
        Course course = courses.get(courseCode);
        if (course == null) {
            throw new NotFoundException("No such course: " + courseCode);
        }
        return course;
    }

    // ------------------------------------------------------------------
    // AREA 2 - Enrollment eligibility and prerequisites
    // ------------------------------------------------------------------

    /**
     * Decides whether a student may take a course.
     *
     * <p>Three conditions, all of which must hold:</p>
     * <ol>
     *   <li>the student record is active</li>
     *   <li>GPA is greater than or equal to the course minimum</li>
     *   <li>every prerequisite of the course has been completed</li>
     * </ol>
     *
     * <p>This method is the subject of the enrollment decision table in
     * {@code docs/decision-table.md}.</p>
     */
    public boolean isEligible(Student student, Course course) {
        if (!student.isActive()) {
            return false;
        }
        if (student.getGpa() < course.getMinGpa()) {
            return false;
        }
        for (String prerequisite : course.getPrerequisites()) {
            if (!student.hasCompleted(prerequisite)) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    // AREA 3 - Course capacity and duplicate enrollment
    // ------------------------------------------------------------------

    /**
     * Attempts to enroll a student in a course.
     *
     * <p>This is the method used for the control-flow graph and the basis path
     * analysis in {@code docs/basis-paths.md}. The decision points are marked
     * D1..D5 in the comments below. Do not renumber them without updating that
     * document.</p>
     *
     * @throws com.swe431.registration.exception.ValidationException if either
     *         identifier is malformed
     * @throws NotFoundException if the student or the course is unknown
     */
    public EnrollmentResult enroll(String studentId, String courseCode) {
        Validator.requireValidStudentId(studentId);
        Validator.requireValidCourseCode(courseCode);

        Student student = findStudent(studentId);
        Course course = findCourse(courseCode);

        // D1 - duplicate enrollment
        if (course.isEnrolled(studentId)) {
            return EnrollmentResult.ALREADY_ENROLLED;
        }

        // D2 - eligibility and prerequisites
        if (!isEligible(student, course)) {
            return EnrollmentResult.NOT_ELIGIBLE;
        }

        // D3 - credit limit
        if (student.getCurrentCredits() + course.getCredits() > MAX_CREDITS_PER_SEMESTER) {
            return EnrollmentResult.CREDIT_LIMIT_EXCEEDED;
        }

        // D4 - capacity
        if (course.isFull()) {
            // D5 - already waiting for a seat
            if (course.isWaitlisted(studentId)) {
                return EnrollmentResult.ALREADY_WAITLISTED;
            }
            course.addToWaitlist(studentId);
            return EnrollmentResult.WAITLISTED;
        }

        course.addStudent(studentId);
        student.addCredits(course.getCredits());
        return EnrollmentResult.ENROLLED;
    }

    // ------------------------------------------------------------------
    // AREA 4 - Course withdrawal
    // ------------------------------------------------------------------

    /**
     * Removes a student from a course and releases the credits.
     *
     * <p>Check order matters and is deliberate: a student who was never
     * enrolled gets NOT_ENROLLED even after the deadline, because the deadline
     * only restricts a withdrawal that would otherwise be possible.</p>
     *
     * <p>When the withdrawal succeeds a seat opens, so the first eligible
     * student on the waitlist is promoted immediately (Area 5).</p>
     */
    public WithdrawalResult withdraw(String studentId, String courseCode) {
        Validator.requireValidStudentId(studentId);
        Validator.requireValidCourseCode(courseCode);

        Student student = findStudent(studentId);
        Course course = findCourse(courseCode);

        if (!course.isEnrolled(studentId)) {
            return WithdrawalResult.NOT_ENROLLED;
        }

        if (currentWeek > WITHDRAWAL_DEADLINE_WEEK) {
            return WithdrawalResult.DEADLINE_PASSED;
        }

        course.removeStudent(studentId);
        student.removeCredits(course.getCredits());

        promoteFromWaitlist(courseCode);

        return WithdrawalResult.WITHDRAWN;
    }

    // ------------------------------------------------------------------
    // AREA 5 - Waitlist and promotion
    // ------------------------------------------------------------------

    /**
     * Promotes the first student on the waitlist who can actually take the seat.
     *
     * <p>Rules:</p>
     * <ul>
     *   <li>the waitlist is first-in first-out</li>
     *   <li>a student at the head who is no longer eligible, or who would go
     *       over the credit limit, is removed from the waitlist and skipped;
     *       the next student is then considered</li>
     *   <li>nothing happens when the course is full or the waitlist is empty</li>
     * </ul>
     *
     * @return true when a student was promoted
     */
    public boolean promoteFromWaitlist(String courseCode) {
        Course course = findCourse(courseCode);

        while (!course.getWaitlist().isEmpty()) {
            if (course.isFull()) {
                return false;
            }

            String candidateId = course.peekWaitlist();
            Student candidate = students.get(candidateId);

            // The candidate leaves the queue whether or not the seat is taken.
            course.removeFromWaitlist(candidateId);

            if (candidate == null || !isEligible(candidate, course)) {
                continue;
            }
            if (candidate.getCurrentCredits() + course.getCredits() > MAX_CREDITS_PER_SEMESTER) {
                continue;
            }

            course.addStudent(candidateId);
            candidate.addCredits(course.getCredits());
            return true;
        }

        return false;
    }

    /**
     * Removes a student from a waitlist without touching their enrollments.
     *
     * @return true when the student was actually on the waitlist
     */
    public boolean leaveWaitlist(String studentId, String courseCode) {
        Validator.requireValidStudentId(studentId);
        Validator.requireValidCourseCode(courseCode);

        Course course = findCourse(courseCode);
        if (!course.isWaitlisted(studentId)) {
            return false;
        }
        course.removeFromWaitlist(studentId);
        return true;
    }
}
