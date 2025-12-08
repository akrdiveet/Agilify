package agilify;

//User Story Model Class for object access
import java.util.ArrayList;
import java.util.List;

public class UserStoryModel {

    private int id;
    private String title;
    private String description;
    private String userAcceptanceTest;
    private String priority;
    private int businessValue;
    private int effortLevel;
    private String linkedSessions;
    private String dependencies;
    private String tags;
    private String status;
    private Integer assigneeId;

    // User Story constructor
    public UserStoryModel(
            int id,
            String title,
            String description,
            String userAcceptanceTest,
            String priority,
            int businessValue,
            int effortLevel,
            String linkedSessions,
            String dependencies,
            String tags,
            String status,
            Integer assigneeId
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.userAcceptanceTest = userAcceptanceTest;
        this.priority = priority;
        this.businessValue = businessValue;
        this.effortLevel = effortLevel;
        this.linkedSessions = linkedSessions;
        this.dependencies = dependencies;
        this.tags = tags;
        this.status = status;
        this.assigneeId = assigneeId;
    }

    //GETTERS & SETTERS
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUserAcceptanceTest() { return userAcceptanceTest; }
    public void setUserAcceptanceTest(String userAcceptanceTest) { this.userAcceptanceTest = userAcceptanceTest; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public int getBusinessValue() { return businessValue; }
    public void setBusinessValue(int businessValue) { this.businessValue = businessValue; }

    public int getEffortLevel() { return effortLevel; }
    public void setEffortLevel(int effortLevel) { this.effortLevel = effortLevel; }

    public String getLinkedSessions() { return linkedSessions; }
    public void setLinkedSessions(String linkedSessions) { this.linkedSessions = linkedSessions; }

    public String getDependencies() { return dependencies; }
    public void setDependencies(String dependencies) { this.dependencies = dependencies; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // From main
    public Integer getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Integer assigneeId) { this.assigneeId = assigneeId; }

    public String getLinkedSessionsTitle() {
        if (linkedSessions == null || linkedSessions.isBlank()) {
            return "";
        }

        String[] ids = linkedSessions.split(",");
        List<String> titles = new ArrayList<>();

        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr.trim());
                StormingSessionModel session = DBHelper.getStormingSessionById(id);
                if (session != null) {
                    titles.add(session.getTitle());
                }
            } catch (Exception ignored) {}
        }

        return String.join(", ", titles);
    }

    public String getDependenciesTitle() {
        if (dependencies == null || dependencies.isBlank()) {
            return "";
        }

        String[] ids = dependencies.split(",");
        List<String> titles = new ArrayList<>();

        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr.trim());
                UserStoryModel story = UserStoryDataAccess.findById(id);
                if (story != null) {
                    titles.add(story.getTitle());
                }
            } catch (Exception ignored) {}
        }

        return String.join(", ", titles);
    }

    public String getLinkedSessions() {
        return linkedSessions;
    }

    public Integer getAssigneeId() {
    	return assigneeId;  
    }

    public String getLinkedSessionsTitle() {
        if (linkedSessions == null || linkedSessions.trim().length() == 0) {
            return "";
        }

        String[] ids = linkedSessions.split(",");
        StringBuilder titles = new StringBuilder();

        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr.trim());
                String sessionTitle = DBHelper.getSessionTitleById(id);

                if (sessionTitle != null) {
                    if (titles.length() > 0) {
                        titles.append(", ");
                    }
                    titles.append(sessionTitle);
                }
            } catch (NumberFormatException e) {
                // Handle case where an ID is not a valid number if necessary
            }
        }

        return titles.toString();
    }
}

