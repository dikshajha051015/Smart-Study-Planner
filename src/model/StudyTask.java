package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StudyTask {
    private String id;
    private String subjectCode;
    private String title;
    private LocalDate dueDate;
    private int estimatedMinutes;
    private Priority priority;
    private TaskStatus status;

    public StudyTask(
            String id,
            String subjectCode,
            String title,
            LocalDate dueDate,
            int estimatedMinutes,
            Priority priority,
            TaskStatus status) {
        this.id = id;
        setSubjectCode(subjectCode);
        setTitle(title);
        setDueDate(dueDate);
        setEstimatedMinutes(estimatedMinutes);
        setPriority(priority);
        setStatus(status);
    }

    public String getId() {
        return id;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        if (subjectCode == null || subjectCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject code cannot be empty.");
        }
        this.subjectCode = subjectCode.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }
        this.title = title.trim();
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new IllegalArgumentException("Due date cannot be null.");
        }
        this.dueDate = dueDate;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public void setEstimatedMinutes(int estimatedMinutes) {
        if (estimatedMinutes <= 0) {
            throw new IllegalArgumentException("Estimated minutes must be greater than 0.");
        }
        this.estimatedMinutes = estimatedMinutes;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = (priority != null) ? priority : Priority.MEDIUM;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = (status != null) ? status : TaskStatus.PENDING;
    }

    public long daysUntilDue(LocalDate today) {
        LocalDate referenceDate = (today != null) ? today : LocalDate.now();
        return ChronoUnit.DAYS.between(referenceDate, dueDate);
    }
}