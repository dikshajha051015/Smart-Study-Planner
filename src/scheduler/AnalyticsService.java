package scheduler;

import java.time.LocalDate;
import java.util.List;
import model.Assessment;
import model.StudyTask;
import model.Subject;
import model.SyllabusModule;
import model.TaskStatus;

public class AnalyticsService {

    public double calculateSubjectSyllabusProgress(Subject subject) {
        if (subject == null || subject.getModules().isEmpty()) {
            return 0.0;
        }
        int totalTopics = 0;
        int completedTopics = 0;

        for (SyllabusModule module : subject.getModules()) {
            totalTopics += module.getTotalTopics();
            completedTopics += module.getCompletedTopics();
        }

        if (totalTopics == 0) {
            return 0.0;
        }
        return (completedTopics * 100.0) / totalTopics;
    }

    public double calculateOverallSyllabusProgress(List<Subject> subjects) {
        if (subjects == null || subjects.isEmpty()) {
            return 0.0;
        }
        int totalTopics = 0;
        int completedTopics = 0;

        for (Subject subject : subjects) {
            if (subject == null) {
                continue;
            }
            for (SyllabusModule module : subject.getModules()) {
                totalTopics += module.getTotalTopics();
                completedTopics += module.getCompletedTopics();
            }
        }

        if (totalTopics == 0) {
            return 0.0;
        }
        return (completedTopics * 100.0) / totalTopics;
    }

    public double calculateSubjectAssessmentAverage(Subject subject) {
        if (subject == null || subject.getAssessments().isEmpty()) {
            return 0.0;
        }
        double totalObtained = 0.0;
        double totalMax = 0.0;

        for (Assessment assessment : subject.getAssessments()) {
            totalObtained += assessment.getMarksObtained();
            totalMax += assessment.getMaxMarks();
        }

        if (totalMax <= 0.0) {
            return 0.0;
        }
        return (totalObtained * 100.0) / totalMax;
    }

    public int countOverdueTasks(List<StudyTask> tasks, LocalDate today) {
        if (tasks == null || tasks.isEmpty()) {
            return 0;
        }
        LocalDate referenceDate = (today != null) ? today : LocalDate.now();
        int count = 0;

        for (StudyTask task : tasks) {
            if (task != null
                    && task.getStatus() != TaskStatus.COMPLETED
                    && task.getDueDate().isBefore(referenceDate)) {
                count++;
            }
        }
        return count;
    }

    public int countCompletedTasks(List<StudyTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (StudyTask task : tasks) {
            if (task != null && task.getStatus() == TaskStatus.COMPLETED) {
                count++;
            }
        }
        return count;
    }
}