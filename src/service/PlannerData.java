package service;

import java.util.ArrayList;
import java.util.List;
import model.StudyTask;
import model.Subject;

public class PlannerData {
    private final List<Subject> subjects;
    private final List<StudyTask> tasks;

    public PlannerData() {
        this.subjects = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    public PlannerData(List<Subject> subjects, List<StudyTask> tasks) {
        this.subjects = (subjects != null) ? new ArrayList<>(subjects) : new ArrayList<>();
        this.tasks = (tasks != null) ? new ArrayList<>(tasks) : new ArrayList<>();
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    public List<StudyTask> getTasks() {
        return tasks;
    }
}