package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Assessment;
import model.Priority;
import model.StudyTask;
import model.Subject;
import model.SyllabusModule;
import model.TaskStatus;

public class PlannerStorageService {
    private static final String DELIM = "|";
    private final Path filePath;

    public PlannerStorageService() {
        this("data/planner_data.txt");
    }

    public PlannerStorageService(String path) {
        this.filePath = Paths.get(path);
    }

    public void save(PlannerData data) throws DataStorageException {
        if (data == null) {
            throw new DataStorageException("Cannot save null planner data.");
        }
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                for (Subject subject : data.getSubjects()) {
                    String examDateStr = (subject.getNextExamDate() != null)
                            ? subject.getNextExamDate().toString()
                            : "NONE";
                    writer.write(String.join(DELIM,
                            "SUBJECT",
                            sanitize(subject.getCode()),
                            sanitize(subject.getName()),
                            examDateStr));
                    writer.newLine();

                    for (SyllabusModule module : subject.getModules()) {
                        writer.write(String.join(DELIM,
                                "MODULE",
                                sanitize(subject.getCode()),
                                String.valueOf(module.getModuleNumber()),
                                sanitize(module.getModuleTitle()),
                                String.valueOf(module.getTotalTopics()),
                                String.valueOf(module.getCompletedTopics())));
                        writer.newLine();
                    }

                    for (Assessment assessment : subject.getAssessments()) {
                        writer.write(String.join(DELIM,
                                "ASSESSMENT",
                                sanitize(subject.getCode()),
                                sanitize(assessment.getName()),
                                assessment.getExamDate().toString(),
                                String.valueOf(assessment.getMarksObtained()),
                                String.valueOf(assessment.getMaxMarks())));
                        writer.newLine();
                    }
                }

                for (StudyTask task : data.getTasks()) {
                    writer.write(String.join(DELIM,
                            "TASK",
                            sanitize(task.getId()),
                            sanitize(task.getSubjectCode()),
                            sanitize(task.getTitle()),
                            task.getDueDate().toString(),
                            String.valueOf(task.getEstimatedMinutes()),
                            task.getPriority().name(),
                            task.getStatus().name()));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Failed to save planner data to " + filePath, e);
        }
    }

    public PlannerData load() throws DataStorageException {
        if (!Files.exists(filePath)) {
            return new PlannerData();
        }

        Map<String, Subject> subjectMap = new LinkedHashMap<>();
        List<StudyTask> tasks = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                String recordType = parts[0];

                try {
                    switch (recordType) {
                        case "SUBJECT":
                            if (parts.length < 4) {
                                throw new DataStorageException("Corrupt SUBJECT record at line " + lineNumber);
                            }
                            LocalDate examDate = "NONE".equals(parts[3]) ? null : LocalDate.parse(parts[3]);
                            Subject subject = new Subject(parts[1], parts[2], examDate);
                            subjectMap.put(subject.getCode(), subject);
                            break;

                        case "MODULE":
                            if (parts.length < 6) {
                                throw new DataStorageException("Corrupt MODULE record at line " + lineNumber);
                            }
                            Subject modSubject = subjectMap.get(parts[1].trim().toUpperCase());
                            if (modSubject == null) {
                                throw new DataStorageException("Module references unknown subject at line " + lineNumber);
                            }
                            SyllabusModule module = new SyllabusModule(
                                    Integer.parseInt(parts[2]),
                                    parts[3],
                                    Integer.parseInt(parts[4]),
                                    Integer.parseInt(parts[5]));
                            modSubject.addModule(module);
                            break;

                        case "ASSESSMENT":
                            if (parts.length < 6) {
                                throw new DataStorageException("Corrupt ASSESSMENT record at line " + lineNumber);
                            }
                            Subject assessSubject = subjectMap.get(parts[1].trim().toUpperCase());
                            if (assessSubject == null) {
                                throw new DataStorageException("Assessment references unknown subject at line " + lineNumber);
                            }
                            Assessment assessment = new Assessment(
                                    parts[2],
                                    LocalDate.parse(parts[3]),
                                    Double.parseDouble(parts[4]),
                                    Double.parseDouble(parts[5]));
                            assessSubject.addAssessment(assessment);
                            break;

                        case "TASK":
                            if (parts.length < 8) {
                                throw new DataStorageException("Corrupt TASK record at line " + lineNumber);
                            }
                            StudyTask task = new StudyTask(
                                    parts[1],
                                    parts[2],
                                    parts[3],
                                    LocalDate.parse(parts[4]),
                                    Integer.parseInt(parts[5]),
                                    Priority.valueOf(parts[6]),
                                    TaskStatus.valueOf(parts[7]));
                            tasks.add(task);
                            break;

                        default:
                            throw new DataStorageException("Unknown record type at line " + lineNumber + ": " + recordType);
                    }
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    throw new DataStorageException("Invalid data format at line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Failed to read planner data from " + filePath, e);
        }

        return new PlannerData(new ArrayList<>(subjectMap.values()), tasks);
    }

    private String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }
}