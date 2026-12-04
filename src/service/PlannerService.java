package service;

import java.util.ArrayList;
import java.util.List;
import model.StudyTask;
import model.Subject;

public class PlannerService {
    private final PlannerStorageService storageService;
    private PlannerData data;

    public PlannerService(PlannerStorageService storageService) throws DataStorageException {
        this.storageService = (storageService != null) ? storageService : new PlannerStorageService();
        this.data = this.storageService.load();
    }

    public List<Subject> getSubjects() {
        return new ArrayList<>(data.getSubjects());
    }

    public List<StudyTask> getTasks() {
        return new ArrayList<>(data.getTasks());
    }

    public void addSubject(Subject subject) throws DataStorageException {
        if (subject == null) {
            throw new IllegalArgumentException("Subject cannot be null.");
        }
        data.getSubjects().add(subject);
        saveAll();
    }

    public void addTask(StudyTask task) throws DataStorageException {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        data.getTasks().add(task);
        saveAll();
    }

    public void saveAll() throws DataStorageException {
        storageService.save(data);
    }
}