package it.unibo.unimanager.view;

import it.unibo.unimanager.controller.UniManagerController;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

/** Main window: one tab for each management area of the university. */
public final class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final Dimension MIN_SIZE = new Dimension(900, 560);

    /**
     * @param controller the controller the view delegates every operation to
     */
    public MainFrame(final UniManagerController controller) {
        super("UniManager - Gestione esami d'ateneo");

        final StudentsPanel students = new StudentsPanel(controller);
        final CoursesPanel courses = new CoursesPanel(controller);
        final ExamSessionsPanel examSessions = new ExamSessionsPanel(controller);
        final GradesPanel grades = new GradesPanel(controller);

        final JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Studenti", students);
        tabs.addTab("Corsi", courses);
        tabs.addTab("Appelli", examSessions);
        tabs.addTab("Voti e medie", grades);
        add(tabs);

        final List<Refreshable> panels = List.of(students, courses, examSessions, grades);
        controller.addListener(() -> panels.forEach(Refreshable::refresh));

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(MIN_SIZE);
        setSize(MIN_SIZE);
        setLocationRelativeTo(null);
    }
}
