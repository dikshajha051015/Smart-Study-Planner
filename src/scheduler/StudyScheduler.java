package scheduler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import model.Priority;
import model.StudyTask;
import model.TaskStatus;

public class StudyScheduler {

    public List<StudyTask> getPrioritizedPendingTasks(List<StudyTask> tasks, LocalDate today) {
        if (tasks == null || tasks.isEmpty()) {
            return new ArrayList<>();
        }
        LocalDate referenceDate = (today != null) ? today : LocalDate.now();

        return tasks.stream()
                .filter(t -> t != null && t.getStatus() != TaskStatus.COMPLETED)
                .sorted(Comparator
                        .comparingLong((StudyTask t) -> t.daysUntilDue(referenceDate))
                        .thenComparingInt((StudyTask t) -> priorityWeight(t.getPriority()))
                        .thenComparingInt(StudyTask::getEstimatedMinutes))
                .collect(Collectors.toList());
    }

    public List<StudyTask> buildDailyStudyPlan(List<StudyTask> tasks, LocalDate today, int availableMinutes) {
        if (availableMinutes <= 0) {
            return new ArrayList<>();
        }

        List<StudyTask> prioritized = getPrioritizedPendingTasks(tasks, today);
        List<StudyTask> planned = new ArrayList<>();
        int remainingMinutes = availableMinutes;

        for (StudyTask task : prioritized) {
            if (task.getEstimatedMinutes() <= remainingMinutes) {
                planned.add(task);
                remainingMinutes -= task.getEstimatedMinutes();
            }
        }
        return planned;
    }

    private int priorityWeight(Priority priority) {
        if (priority == null) {
            return 2;
        }
        switch (priority) {
            case HIGH:
                return 1;
            case MEDIUM:
                return 2;
            case LOW:
                return 3;
            default:
                return 2;
        }
    }
}