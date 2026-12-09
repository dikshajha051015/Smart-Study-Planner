package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Assessment;
import model.Priority;
import model.StudyTask;
import model.Subject;
import model.TaskStatus;
import scheduler.AnalyticsService;
import scheduler.StudyScheduler;
import service.DataStorageException;
import service.PlannerService;
import service.PlannerStorageService;

public class PlannerFrame extends JFrame {
    private final PlannerService plannerService;
    private final StudyScheduler studyScheduler;
    private final AnalyticsService analyticsService;

    private final DefaultTableModel taskTableModel;
    private final DefaultTableModel subjectTableModel;
    private final DefaultTableModel assessmentTableModel;
    private final JLabel summaryLabel;

    public PlannerFrame() throws DataStorageException {
        this(new PlannerService(new PlannerStorageService()));
    }

    public PlannerFrame(PlannerService plannerService) {
        if (plannerService == null) {
            throw new IllegalArgumentException("PlannerService cannot be null.");
        }
        this.plannerService = plannerService;
        this.studyScheduler = new StudyScheduler();
        this.analyticsService = new AnalyticsService();

        setTitle("Smart Study Planner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 640);
        setLocationRelativeTo(null);

        taskTableModel = new DefaultTableModel(
                new String[]{"ID", "Subject", "Task", "Due Date", "Mins", "Priority", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        subjectTableModel = new DefaultTableModel(
                new String[]{"Code", "Subject", "Exam Date", "Modules", "Syllabus %"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        assessmentTableModel = new DefaultTableModel(
                new String[]{"Subject", "Assessment", "Date", "Obtained", "Max", "Score %"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        summaryLabel = new JLabel("Overall Syllabus: 0.0% | Completed: 0 | Overdue: 0");

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Study Tasks", createStudyTasksPanel());
        tabbedPane.addTab("Subjects & Syllabus", createSubjectsPanel());
        tabbedPane.addTab("Assessments", createAssessmentsPanel());

        add(tabbedPane, BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        refreshAllViews();
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.add(summaryLabel);
        return bar;
    }

    private JPanel createStudyTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JTextField subjectField = new JTextField("CS101", 7);
        JTextField titleField = new JTextField(16);
        JTextField dueDateField = new JTextField(LocalDate.now().plusDays(1).toString(), 9);
        JTextField minutesField = new JTextField("45", 5);
        JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
        JComboBox<TaskStatus> statusBox = new JComboBox<>(TaskStatus.values());
        JButton addButton = new JButton("Add Task");

        formPanel.add(new JLabel("Subject:"));
        formPanel.add(subjectField);
        formPanel.add(new JLabel("Task:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Due:"));
        formPanel.add(dueDateField);
        formPanel.add(new JLabel("Mins:"));
        formPanel.add(minutesField);
        formPanel.add(new JLabel("Priority:"));
        formPanel.add(priorityBox);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusBox);
        formPanel.add(addButton);

        JTable taskTable = new JTable(taskTableModel);
        JScrollPane scrollPane = new JScrollPane(taskTable);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton completeButton = new JButton("Mark Completed");
        JButton deleteButton = new JButton("Delete Task");
        JButton dailyPlanButton = new JButton("Daily Plan (120m)");
        actionsPanel.add(completeButton);
        actionsPanel.add(deleteButton);
        actionsPanel.add(dailyPlanButton);

        addButton.addActionListener(e -> {
            try {
                String subjectCode = subjectField.getText().trim();
                String title = titleField.getText().trim();
                LocalDate dueDate = LocalDate.parse(dueDateField.getText().trim());
                int minutes = Integer.parseInt(minutesField.getText().trim());

                if (subjectCode.isEmpty()) {
                    throw new IllegalArgumentException("Subject code cannot be empty.");
                }
                if (title.isEmpty()) {
                    throw new IllegalArgumentException("Task title cannot be empty.");
                }
                if (minutes <= 0) {
                    throw new IllegalArgumentException("Estimated minutes must be greater than 0.");
                }

                String id = "T-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                StudyTask task = new StudyTask(
                        id,
                        subjectCode,
                        title,
                        dueDate,
                        minutes,
                        (Priority) priorityBox.getSelectedItem(),
                        (TaskStatus) statusBox.getSelectedItem());

                plannerService.addTask(task);
                titleField.setText("");
                minutesField.setText("45");
                titleField.requestFocusInWindow();
                refreshAllViews();
            } catch (DateTimeParseException ex) {
                showWarning("Invalid date format. Use YYYY-MM-DD.");
            } catch (NumberFormatException ex) {
                showWarning("Estimated minutes must be a valid number.");
            } catch (IllegalArgumentException | DataStorageException ex) {
                showWarning(ex.getMessage());
            }
        });

        completeButton.addActionListener(e -> {
            int row = taskTable.getSelectedRow();
            if (row < 0) {
                showWarning("Select a task row first.");
                return;
            }
            String taskId = taskTableModel.getValueAt(row, 0).toString();
            StudyTask task = plannerService.findTaskById(taskId);
            if (task == null) {
                showWarning("Selected task not found.");
                return;
            }
            try {
                plannerService.updateTask(
                        task.getId(),
                        task.getTitle(),
                        task.getDueDate(),
                        task.getEstimatedMinutes(),
                        task.getPriority(),
                        TaskStatus.COMPLETED);
                refreshAllViews();
            } catch (DataStorageException ex) {
                showWarning("Could not update task: " + ex.getMessage());
            }
        });

        deleteButton.addActionListener(e -> {
            int row = taskTable.getSelectedRow();
            if (row < 0) {
                showWarning("Select a task row to delete.");
                return;
            }
            String taskId = taskTableModel.getValueAt(row, 0).toString();
            try {
                if (!plannerService.deleteTask(taskId)) {
                    showWarning("Task not found: " + taskId);
                }
                refreshAllViews();
            } catch (DataStorageException ex) {
                showWarning("Could not delete task: " + ex.getMessage());
            }
        });

        dailyPlanButton.addActionListener(e -> {
            List<StudyTask> plan = studyScheduler.buildDailyStudyPlan(
                    plannerService.getTasks(), LocalDate.now(), 120);
            if (plan.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No pending tasks fit in today's 120-minute plan.",
                        "Daily Study Plan",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            StringBuilder sb = new StringBuilder("Today's Recommended Plan (120 mins):\n\n");
            for (StudyTask t : plan) {
                sb.append("- [").append(t.getSubjectCode()).append("] ")
                  .append(t.getTitle()).append(" (")
                  .append(t.getEstimatedMinutes()).append("m, ")
                  .append(t.getPriority()).append(")\n");
            }
            JOptionPane.showMessageDialog(
                    this, sb.toString(), "Daily Study Plan", JOptionPane.INFORMATION_MESSAGE);
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSubjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JTextField codeField = new JTextField("CS102", 7);
        JTextField nameField = new JTextField(18);
        JTextField examDateField = new JTextField(LocalDate.now().plusDays(14).toString(), 9);
        JButton addSubjectButton = new JButton("Add Subject");

        formPanel.add(new JLabel("Code:"));
        formPanel.add(codeField);
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Exam Date:"));
        formPanel.add(examDateField);
        formPanel.add(addSubjectButton);

        JTable subjectTable = new JTable(subjectTableModel);
        JScrollPane scrollPane = new JScrollPane(subjectTable);

        addSubjectButton.addActionListener(e -> {
            try {
                String code = codeField.getText().trim();
                String name = nameField.getText().trim();
                if (code.isEmpty() || name.isEmpty()) {
                    throw new IllegalArgumentException("Subject code and name are required.");
                }
                LocalDate examDate = LocalDate.parse(examDateField.getText().trim());
                plannerService.addSubject(new Subject(code, name, examDate));
                nameField.setText("");
                refreshAllViews();
            } catch (DateTimeParseException ex) {
                showWarning("Invalid exam date. Use YYYY-MM-DD.");
            } catch (IllegalArgumentException | DataStorageException ex) {
                showWarning(ex.getMessage());
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAssessmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JTextField codeField = new JTextField("CS101", 7);
        JTextField nameField = new JTextField(14);
        JTextField dateField = new JTextField(LocalDate.now().toString(), 9);
        JTextField obtainedField = new JTextField("25", 5);
        JTextField maxField = new JTextField("30", 5);
        JButton addAssessmentButton = new JButton("Add Assessment");

        formPanel.add(new JLabel("Subject:"));
        formPanel.add(codeField);
        formPanel.add(new JLabel("Assessment:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Date:"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Marks:"));
        formPanel.add(obtainedField);
        formPanel.add(new JLabel("/"));
        formPanel.add(maxField);
        formPanel.add(addAssessmentButton);

        JTable assessmentTable = new JTable(assessmentTableModel);
        JScrollPane scrollPane = new JScrollPane(assessmentTable);

        addAssessmentButton.addActionListener(e -> {
            try {
                String code = codeField.getText().trim();
                String name = nameField.getText().trim();
                if (code.isEmpty() || name.isEmpty()) {
                    throw new IllegalArgumentException("Subject code and assessment name are required.");
                }
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                double obtained = Double.parseDouble(obtainedField.getText().trim());
                double max = Double.parseDouble(maxField.getText().trim());

                Subject subject = plannerService.findSubjectByCode(code);
                if (subject == null) {
                    throw new IllegalArgumentException("Subject not found: " + code);
                }

                subject.addAssessment(new Assessment(name, date, obtained, max));
                plannerService.saveAll();
                nameField.setText("");
                refreshAllViews();
            } catch (DateTimeParseException ex) {
                showWarning("Invalid date format. Use YYYY-MM-DD.");
            } catch (NumberFormatException ex) {
                showWarning("Marks must be valid numbers.");
            } catch (IllegalArgumentException | DataStorageException ex) {
                showWarning(ex.getMessage());
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshAllViews() {
        taskTableModel.setRowCount(0);
        List<StudyTask> tasks = plannerService.getTasks();
        for (StudyTask t : tasks) {
            taskTableModel.addRow(new Object[]{
                    t.getId(),
                    t.getSubjectCode(),
                    t.getTitle(),
                    t.getDueDate(),
                    t.getEstimatedMinutes(),
                    t.getPriority(),
                    t.getStatus()
            });
        }

        subjectTableModel.setRowCount(0);
        assessmentTableModel.setRowCount(0);
        List<Subject> subjects = plannerService.getSubjects();
        for (Subject s : subjects) {
            double syllabusPct = analyticsService.calculateSubjectSyllabusProgress(s);
            subjectTableModel.addRow(new Object[]{
                    s.getCode(),
                    s.getName(),
                    s.getNextExamDate(),
                    s.getModules().size(),
                    String.format("%.1f%%", syllabusPct)
            });

            for (Assessment a : s.getAssessments()) {
                assessmentTableModel.addRow(new Object[]{
                        s.getCode(),
                        a.getName(),
                        a.getExamDate(),
                        a.getMarksObtained(),
                        a.getMaxMarks(),
                        String.format("%.1f%%", a.getPercentage())
                });
            }
        }

        LocalDate today = LocalDate.now();
        double overallSyllabus = analyticsService.calculateOverallSyllabusProgress(subjects);
        int completed = analyticsService.countCompletedTasks(tasks);
        int overdue = analyticsService.countOverdueTasks(tasks, today);

        summaryLabel.setText(String.format(
                "Overall Syllabus: %.1f%% | Completed Tasks: %d | Overdue Tasks: %d",
                overallSyllabus, completed, overdue));
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                PlannerFrame frame = new PlannerFrame();
                frame.setVisible(true);
            } catch (DataStorageException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start planner: " + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}