package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Subject {
    private String code;
    private String name;
    private LocalDate nextExamDate;
    private final List<SyllabusModule> modules;
    private final List<Assessment> assessments;

    public Subject(String code, String name, LocalDate nextExamDate) {
        setCode(code);
        setName(name);
        this.nextExamDate = nextExamDate;
        this.modules = new ArrayList<>();
        this.assessments = new ArrayList<>();
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject code cannot be empty.");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name cannot be empty.");
        }
        this.name = name.trim();
    }

    public LocalDate getNextExamDate() {
        return nextExamDate;
    }

    public void setNextExamDate(LocalDate nextExamDate) {
        this.nextExamDate = nextExamDate;
    }

    public List<SyllabusModule> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public void addModule(SyllabusModule module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null.");
        }
        modules.add(module);
    }

    public void removeModule(int moduleNumber) {
        modules.removeIf(m -> m.getModuleNumber() == moduleNumber);
    }

    public List<SyllabusModule> getInternalModules() {
        return modules;
    }

    public List<Assessment> getAssessments() {
        return Collections.unmodifiableList(assessments);
    }

    public void addAssessment(Assessment assessment) {
        if (assessment == null) {
            throw new IllegalArgumentException("Assessment cannot be null.");
        }
        assessments.add(assessment);
    }

    public void removeAssessment(String assessmentName) {
        if (assessmentName != null) {
            assessments.removeIf(a -> a.getName().equalsIgnoreCase(assessmentName.trim()));
        }
    }
}