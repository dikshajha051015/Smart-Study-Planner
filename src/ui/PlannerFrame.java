package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

public class PlannerFrame extends JFrame {
    private final JTabbedPane tabbedPane;

    public PlannerFrame() {
        setTitle("Smart Study Planner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 620);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Study Tasks", createStudyTasksPanel());
        tabbedPane.addTab("Subjects & Syllabus", createSubjectsPanel());
        tabbedPane.addTab("Assessments", createAssessmentsPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createStudyTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JTextField titleField = new JTextField(18);
        JTextField subjectField = new JTextField(12);
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "In Progress", "Completed"});
        JButton addButton = new JButton("Add Task");

        formPanel.add(new JLabel("Task:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Subject:"));
        formPanel.add(subjectField);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusBox);
        formPanel.add(addButton);

        String[] columns = {"Task", "Subject", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable taskTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(taskTable);

        addButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String subject = subjectField.getText().trim();
            String status = (String) statusBox.getSelectedItem();

            try {
                if (title.isEmpty()) {
                    throw new IllegalArgumentException("Task title cannot be empty.");
                }
                if (subject.isEmpty()) {
                    subject = "General";
                }

                tableModel.addRow(new Object[]{title, subject, status});
                titleField.setText("");
                subjectField.setText("");
                statusBox.setSelectedIndex(0);
                titleField.requestFocusInWindow();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Input Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to add task: " + ex.getMessage(),
                        "Unexpected Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSubjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] columns = {"Subject", "Module", "Progress"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAssessmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        String[] columns = {"Assessment", "Subject", "Score / Target"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PlannerFrame frame = new PlannerFrame();
            frame.setVisible(true);
        });
    }
}