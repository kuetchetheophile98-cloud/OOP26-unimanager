package it.unibo.unimanager.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * The grade a student obtained in an exam session. The object is immutable and
 * validates its own constraints on creation: value between 18 and 30, honors
 * ("lode") allowed only with 30.
 */
public final class Grade {

    /** Minimum passing grade. */
    public static final int MIN_VALUE = 18;
    /** Maximum grade. */
    public static final int MAX_VALUE = 30;

    private final int id;
    private final Student student;
    private final ExamSession examSession;
    private final int value;
    private final boolean honors;
    private final LocalDate registrationDate;

    /**
     * @param id internal identifier
     * @param student the evaluated student
     * @param examSession the exam session in which the grade was obtained
     * @param value the grade, between {@value #MIN_VALUE} and {@value #MAX_VALUE}
     * @param honors {@code true} for "30 e lode"
     * @param registrationDate date on which the grade was registered
     * @throws InvalidGradeException if the value is out of range or honors are given without 30
     */
    public Grade(final int id, final Student student, final ExamSession examSession, final int value,
            final boolean honors, final LocalDate registrationDate) {
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new InvalidGradeException(
                    "Il voto deve essere tra " + MIN_VALUE + " e " + MAX_VALUE + ".");
        }
        if (honors && value != MAX_VALUE) {
            throw new InvalidGradeException("La lode può essere assegnata solo con 30.");
        }
        this.id = id;
        this.student = Objects.requireNonNull(student, "Lo studente è obbligatorio.");
        this.examSession = Objects.requireNonNull(examSession, "L'appello è obbligatorio.");
        this.value = value;
        this.honors = honors;
        this.registrationDate = Objects.requireNonNull(registrationDate, "La data è obbligatoria.");
    }

    /** @return the internal identifier */
    public int getId() {
        return id;
    }

    /** @return the evaluated student */
    public Student getStudent() {
        return student;
    }

    /** @return the exam session of the grade */
    public ExamSession getExamSession() {
        return examSession;
    }

    /** @return the course the grade refers to */
    public Course getCourse() {
        return examSession.getCourse();
    }

    /** @return the numeric value (30 also for "30 e lode") */
    public int getValue() {
        return value;
    }

    /** @return {@code true} if the grade is "30 e lode" */
    public boolean hasHonors() {
        return honors;
    }

    /** @return the registration date */
    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    /** @return the grade as text, for example "28" or "30L" */
    public String getLabel() {
        return honors ? value + "L" : String.valueOf(value);
    }

    @Override
    public boolean equals(final Object other) {
        return other instanceof Grade && ((Grade) other).id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return id + " - " + student.getFullName() + " -> " + getLabel()
                + " (" + getCourse().getName() + " il " + examSession.getDate() + ")";
    }
}
