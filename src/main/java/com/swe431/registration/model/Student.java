package com.swe431.registration.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * A student record.
 *
 * <p>The mutable state that tests should check after an operation is
 * {@code currentCredits} and {@code completedCourses}.</p>
 */
public class Student {

    private final String id;
    private final String name;
    private final double gpa;
    private final Set<String> completedCourses = new HashSet<>();
    private int currentCredits;
    private boolean active = true;

    public Student(String id, String name, double gpa) {
        this.id = id;
        this.name = name;
        this.gpa = gpa;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getGpa() {
        return gpa;
    }

    public int getCurrentCredits() {
        return currentCredits;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /** Records a course the student has already passed (used for prerequisites). */
    public void addCompletedCourse(String courseCode) {
        completedCourses.add(courseCode);
    }

    public boolean hasCompleted(String courseCode) {
        return completedCourses.contains(courseCode);
    }

    public Set<String> getCompletedCourses() {
        return Collections.unmodifiableSet(completedCourses);
    }

    /** Increases the current credit load. Called when an enrollment succeeds. */
    public void addCredits(int credits) {
        this.currentCredits += credits;
    }

    /**
     * Decreases the current credit load. Called on withdrawal.
     * The load never drops below zero.
     */
    public void removeCredits(int credits) {
        this.currentCredits = Math.max(0, this.currentCredits - credits);
    }

    @Override
    public String toString() {
        return "Student{" + id + ", " + name + ", gpa=" + gpa + ", credits=" + currentCredits + "}";
    }
}
