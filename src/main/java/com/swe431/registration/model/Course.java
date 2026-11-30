package com.swe431.registration.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A course offering.
 *
 * <p>Enrolled students are kept in insertion order and the waitlist is a
 * FIFO queue, so promotion order is deterministic and therefore testable.</p>
 */
public class Course {

    private final String code;
    private final String title;
    private final int credits;
    private final int capacity;
    private final double minGpa;
    private final Set<String> prerequisites = new HashSet<>();
    private final Set<String> enrolledStudents = new LinkedHashSet<>();
    private final List<String> waitlist = new ArrayList<>();

    public Course(String code, String title, int credits, int capacity, double minGpa) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.capacity = capacity;
        this.minGpa = minGpa;
    }

    /** Convenience constructor for courses with no GPA requirement. */
    public Course(String code, String title, int credits, int capacity) {
        this(code, title, credits, capacity, 0.0);
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getCredits() {
        return credits;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getMinGpa() {
        return minGpa;
    }

    public void addPrerequisite(String courseCode) {
        prerequisites.add(courseCode);
    }

    public Set<String> getPrerequisites() {
        return Collections.unmodifiableSet(prerequisites);
    }

    public Set<String> getEnrolledStudents() {
        return Collections.unmodifiableSet(enrolledStudents);
    }

    public List<String> getWaitlist() {
        return Collections.unmodifiableList(waitlist);
    }

    public int getEnrolledCount() {
        return enrolledStudents.size();
    }

    /** Remaining seats. Zero when the course is full. */
    public int getAvailableSeats() {
        return capacity - enrolledStudents.size();
    }

    public boolean isFull() {
        return enrolledStudents.size() >= capacity;
    }

    public boolean isEnrolled(String studentId) {
        return enrolledStudents.contains(studentId);
    }

    public boolean isWaitlisted(String studentId) {
        return waitlist.contains(studentId);
    }

    public void addStudent(String studentId) {
        enrolledStudents.add(studentId);
    }

    public void removeStudent(String studentId) {
        enrolledStudents.remove(studentId);
    }

    public void addToWaitlist(String studentId) {
        waitlist.add(studentId);
    }

    public void removeFromWaitlist(String studentId) {
        waitlist.remove(studentId);
    }

    /** Returns the student at the head of the waitlist, or null when empty. */
    public String peekWaitlist() {
        return waitlist.isEmpty() ? null : waitlist.get(0);
    }

    @Override
    public String toString() {
        return "Course{" + code + ", " + enrolledStudents.size() + "/" + capacity
                + ", waitlist=" + waitlist.size() + "}";
    }
}
