package model;

import java.time.LocalDate;

public class Assessment {
    private String name;
    private LocalDate examDate;
    private double marksObtained;
    private double maxMarks;

    public Assessment(String name, LocalDate examDate, double marksObtained, double maxMarks) {
        setName(name);
        setExamDate(examDate);
        setMaxMarks(maxMarks);
        setMarksObtained(marksObtained);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Assessment name cannot be empty.");
        }
        this.name = name.trim();
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        if (examDate == null) {
            throw new IllegalArgumentException("Exam date cannot be null.");
        }
        this.examDate = examDate;
    }

    public double getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(double marksObtained) {
        if (marksObtained < 0 || marksObtained > maxMarks) {
            throw new IllegalArgumentException("Marks obtained must be between 0 and max marks.");
        }
        this.marksObtained = marksObtained;
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(double maxMarks) {
        if (maxMarks <= 0) {
            throw new IllegalArgumentException("Max marks must be greater than 0.");
        }
        this.maxMarks = maxMarks;
    }

    public double getPercentage() {
        return (marksObtained * 100.0) / maxMarks;
    }
}