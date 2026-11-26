package it.unibo.unimanager.model;

/** Raised when a student already has a registered grade for the same exam session. */
public class DuplicateGradeException extends DomainException {

    private static final long serialVersionUID = 1L;

    /**
     * @param student the student involved
     * @param examSession the exam session involved
     */
    public DuplicateGradeException(final Student student, final ExamSession examSession) {
        super("Per " + student.getFullName() + " esiste già un voto per l'appello " + examSession.getId() + ".");
    }
}
