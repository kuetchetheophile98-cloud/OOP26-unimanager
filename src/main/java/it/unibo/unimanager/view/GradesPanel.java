package it.unibo.unimanager.view;

import it.unibo.unimanager.controller.UniManagerController;
import it.unibo.unimanager.model.Course;
import it.unibo.unimanager.model.DomainException;
import it.unibo.unimanager.model.ExamSession;
import it.unibo.unimanager.model.Grade;
import it.unibo.unimanager.model.Student;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/** Tab to register grades and consult the averages per student and per course. */
final class GradesPanel extends JPanel implements Refreshable {

    private static final long serialVersionUID = 1L;
    private static final String EMPTY = " ";

    private final transient UniManagerController controller;
    private final JComboBox<Student> students = new JComboBox<>();
    private final JComboBox<ExamSession> examSessions = new JComboBox<>();
    private final JSpinner gradeValue = new JSpinner(
            new SpinnerNumberModel(Grade.MIN_VALUE, Grade.MIN_VALUE, Grade.MAX_VALUE, 1));
    private final JCheckBox honors = new JCheckBox("30 e lode");
    private final JComboBox<Student> averageStudents = new JComboBox<>();
    private final JLabel studentResult = new JLabel(EMPTY);
    private final JComboBox<Course> averageCourses = new JComboBox<>();
    private final JLabel courseResult = new JLabel(EMPTY);
    private final DataTable table = new DataTable("ID", "Studente", "Corso", "Appello", "Voto", "Registrato il");

    GradesPanel(final UniManagerController controller) {
        super(new BorderLayout(8, 8));
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        honors.setEnabled(false);
        gradeValue.addChangeListener(e -> {
            final boolean maximum = (Integer) gradeValue.getValue() == Grade.MAX_VALUE;
            honors.setEnabled(maximum);
            if (!maximum) {
                honors.setSelected(false);
            }
        });

        final Form register = new Form("Registra voto");
        register.add("Studente", students);
        register.add("Appello", examSessions);
        register.add("Voto", gradeValue);
        register.add("", honors);
        final JButton registerButton = new JButton("Registra voto");
        registerButton.addActionListener(e -> registerGrade());
        register.add(registerButton);

        final Form averages = new Form("Medie");
        averages.add("Studente", averageStudents);
        final JButton studentButton = new JButton("Calcola media studente");
        studentButton.addActionListener(e -> showStudentAverage());
        averages.add(studentButton);
        averages.add("Risultato", studentResult);
        averages.add("Corso", averageCourses);
        final JButton courseButton = new JButton("Calcola media corso");
        courseButton.addActionListener(e -> showCourseAverage());
        averages.add(courseButton);
        averages.add("Risultato", courseResult);

        final JPanel forms = new JPanel(new GridLayout(1, 2, 8, 8));
        forms.add(register);
        forms.add(averages);

        add(forms, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private void registerGrade() {
        final Student student = (Student) students.getSelectedItem();
        final ExamSession examSession = (ExamSession) examSessions.getSelectedItem();
        if (student == null || examSession == null) {
            GuiUtils.showError(this, "Servono almeno uno studente e un appello.");
            return;
        }
        try {
            controller.registerGrade(student.getId(), examSession.getId(),
                    (Integer) gradeValue.getValue(), honors.isSelected());
        } catch (DomainException ex) {
            GuiUtils.showError(this, ex.getMessage());
        }
    }

    private void showStudentAverage() {
        final Student student = (Student) averageStudents.getSelectedItem();
        if (student == null) {
            GuiUtils.showError(this, "Nessuno studente selezionato.");
            return;
        }
        try {
            final OptionalDouble arithmetic = controller.arithmeticAverage(student.getId());
            final OptionalDouble weighted = controller.weightedAverage(student.getId());
            if (arithmetic.isEmpty() || weighted.isEmpty()) {
                studentResult.setText("Nessun voto registrato.");
            } else {
                studentResult.setText(String.format("Aritmetica %.2f  |  Ponderata %.2f",
                        arithmetic.getAsDouble(), weighted.getAsDouble()));
            }
        } catch (DomainException ex) {
            GuiUtils.showError(this, ex.getMessage());
        }
    }

    private void showCourseAverage() {
        final Course course = (Course) averageCourses.getSelectedItem();
        if (course == null) {
            GuiUtils.showError(this, "Nessun corso selezionato.");
            return;
        }
        try {
            final OptionalDouble average = controller.courseAverage(course.getId());
            if (average.isEmpty()) {
                courseResult.setText("Nessun voto registrato.");
            } else {
                courseResult.setText(String.format("Media %.2f", average.getAsDouble()));
            }
        } catch (DomainException ex) {
            GuiUtils.showError(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        GuiUtils.fill(students, controller.students());
        GuiUtils.fill(examSessions, controller.examSessions());
        GuiUtils.fill(averageStudents, controller.students());
        GuiUtils.fill(averageCourses, controller.courses());
        studentResult.setText(EMPTY);
        courseResult.setText(EMPTY);
        final List<Object[]> rows = new ArrayList<>();
        for (final Grade g : controller.grades()) {
            rows.add(new Object[] {
                g.getId(), g.getStudent().getFullName(), g.getCourse().getName(),
                g.getExamSession().getId(), g.getLabel(), g.getRegistrationDate()
            });
        }
        table.setRows(rows);
    }
}
