package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Priority;
import model.StudyTask;
import model.Subject;
import model.SyllabusModule;
import model.TaskStatus;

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

    public StudyTask findTaskById(String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            return null;
        }
        String targetId = taskId.trim();
        for (StudyTask task : data.getTasks()) {
            if (task.getId().equals(targetId)) {
                return task;
            }
        }
        return null;
    }

    public void addSubject(Subject subject) throws DataStorageException {
        if (subject == null) {
            throw new IllegalArgumentException("Subject cannot be null.");
        }
        data.getSubjects().add(subject);
        saveAll();
    }

    public boolean updateSubject(String code, String newName, LocalDate newExamDate) throws DataStorageException {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        String targetCode = code.trim().toUpperCase();
        for (Subject subject : data.getSubjects()) {
            if (subject.getCode().equals(targetCode)) {
                subject.setName(newName);
                subject.setNextExamDate(newExamDate);
                saveAll();
                return true;
            }
        }
        return false;
    }

    public boolean deleteSubject(String code) throws DataStorageException {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        String targetCode = code.trim().toUpperCase();
        boolean removed = data.getSubjects().removeIf(s -> s.getCode().equals(targetCode));
        if (removed) {
            data.getTasks().removeIf(t -> t.getSubjectCode().equalsIgnoreCase(targetCode));
            saveAll();
        }
        return removed;
    }

    public void addTask(StudyTask task) throws DataStorageException {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }
        data.getTasks().add(task);
        saveAll();
    }

    public boolean updateTask(
            String taskId,
            String newTitle,
            LocalDate newDueDate,
            int newEstimatedMinutes,
            Priority newPriority,
            TaskStatus newStatus) throws DataStorageException {
        if (taskId == null || taskId.trim().isEmpty()) {
            return false;
        }
        for (StudyTask task : data.getTasks()) {
            if (task.getId().equals(taskId.trim())) {
                task.setTitle(newTitle);
                task.setDueDate(newDueDate);
                task.setEstimatedMinutes(newEstimatedMinutes);
                task.setPriority(newPriority);
                task.setStatus(newStatus);
                saveAll();
                return true;
            }
        }
        return false;
    }

    public boolean deleteTask(String taskId) throws DataStorageException {
        if (taskId == null || taskId.trim().isEmpty()) {
            return false;
        }
        boolean removed = data.getTasks().removeIf(t -> t.getId().equals(taskId.trim()));
        if (removed) {
            saveAll();
        }
        return removed;
    }

    public Subject findSubjectByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        String targetCode = code.trim().toUpperCase();
        for (Subject subject : data.getSubjects()) {
            if (subject.getCode().equals(targetCode)) {
                return subject;
            }
        }
        return null;
    }

    public boolean updateModuleCompletion(String subjectCode, int moduleNumber, int completedTopics)
            throws DataStorageException {
        Subject subject = findSubjectByCode(subjectCode);
        if (subject == null) {
            return false;
        }
        for (SyllabusModule module : subject.getModules()) {
            if (module.getModuleNumber() == moduleNumber) {
                module.setCompletedTopics(completedTopics);
                saveAll();
                return true;
            }
        }
        return false;
    }

    public void saveAll() throws DataStorageException {
        storageService.save(data);
    }
}