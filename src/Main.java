import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Assessment;
import model.Priority;
import model.StudyTask;
import model.Subject;
import model.SyllabusModule;
import model.TaskStatus;
import service.DataStorageException;
import service.PlannerData;
import service.PlannerStorageService;

public class Main {
    public static void main(String[] args) {
        PlannerStorageService storage = new PlannerStorageService();

        Subject physics = new Subject("CS101", "Data Structures", LocalDate.now().plusDays(12));
        physics.addModule(new SyllabusModule(1, "Arrays and Linked Lists", 6, 6));
        physics.addModule(new SyllabusModule(2, "Stacks and Queues", 5, 3));
        physics.addAssessment(new Assessment("Internal 1", LocalDate.now().minusDays(10), 26, 30));

        List<Subject> subjects = new ArrayList<>();
        subjects.add(physics);

        List<StudyTask> tasks = new ArrayList<>();
        tasks.add(new StudyTask(
                "T1",
                "CS101",
                "Practice stack applications",
                LocalDate.now().plusDays(2),
                60,
                Priority.HIGH,
                TaskStatus.PENDING));

        try {
            storage.save(new PlannerData(subjects, tasks));
            PlannerData loaded = storage.load();

            System.out.println("Loaded subjects: " + loaded.getSubjects().size());
            System.out.println("First subject: " + loaded.getSubjects().get(0).getName());
            System.out.println("Loaded tasks: " + loaded.getTasks().size());
            System.out.println("First task: " + loaded.getTasks().get(0).getTitle());
        } catch (DataStorageException e) {
            System.err.println("Storage error: " + e.getMessage());
        }
    }
}