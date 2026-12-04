package model;

public class SyllabusModule {
    private int moduleNumber;
    private String moduleTitle;
    private int totalTopics;
    private int completedTopics;

    public SyllabusModule(int moduleNumber, String moduleTitle, int totalTopics, int completedTopics) {
        if (moduleNumber <= 0) {
            throw new IllegalArgumentException("Module number must be greater than 0.");
        }
        this.moduleNumber = moduleNumber;
        setModuleTitle(moduleTitle);
        setTotalTopics(totalTopics);
        setCompletedTopics(completedTopics);
    }

    public int getModuleNumber() {
        return moduleNumber;
    }

    public String getModuleTitle() {
        return moduleTitle;
    }

    public void setModuleTitle(String moduleTitle) {
        if (moduleTitle == null || moduleTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Module title cannot be empty.");
        }
        this.moduleTitle = moduleTitle.trim();
    }

    public int getTotalTopics() {
        return totalTopics;
    }

    public void setTotalTopics(int totalTopics) {
        if (totalTopics <= 0) {
            throw new IllegalArgumentException("Total topics must be greater than 0.");
        }
        this.totalTopics = totalTopics;
        if (this.completedTopics > totalTopics) {
            this.completedTopics = totalTopics;
        }
    }

    public int getCompletedTopics() {
        return completedTopics;
    }

    public void setCompletedTopics(int completedTopics) {
        if (completedTopics < 0 || completedTopics > totalTopics) {
            throw new IllegalArgumentException("Completed topics must be between 0 and total topics.");
        }
        this.completedTopics = completedTopics;
    }

    public double getCompletionPercentage() {
        return (completedTopics * 100.0) / totalTopics;
    }
}