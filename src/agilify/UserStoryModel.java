package agilify;

// User Story Model Class for object access
public class UserStoryModel {


    private final int id;
    private final String title;
    private final String description;
    private final String userAcceptanceTest;
    private final String priority;
    private final int businessValue;
    private final int effortLevel;
    private final String dependencies;
    private final String tags;
    private final String status;
    private final String linkedSessions;
    private final Integer assigneeId;


    // User Story constructor
    public UserStoryModel(int id, String title, String description, String userAcceptanceTest,
                          String priority, int businessValue, int effortLevel,
                          String dependencies, String tags, String status, String linkedSessions, Integer assigneeId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.userAcceptanceTest = userAcceptanceTest;
        this.priority = priority;
        this.businessValue = businessValue;
        this.effortLevel = effortLevel;
        this.dependencies = dependencies;
        this.tags = tags;
        this.status = status;
        this.linkedSessions = linkedSessions;
        this.assigneeId = assigneeId;
    }

    // Getter methods
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getUserAcceptanceTest() {
        return userAcceptanceTest;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public int getBusinessValue() {
        return businessValue;
    }

    public int getEffortLevel() {
        return effortLevel;
    }

    public String getDependencies() {
        return dependencies;
    }
    
    public String getDependenciesTitle() {
    	if (dependencies == null || dependencies.trim().length() ==0) {
    		return "";
    	}
    	
    	String[] ids = dependencies.split(",");
    	String titles= "";
    	for (String id : ids) {
    		UserStoryModel us = DBHelper.getUserStoryById(Integer.parseInt(id));
    		if (titles.length()>0) {
    			titles = titles.concat(", ");
    		}
    		titles =titles.concat(us.getTitle() );
    	}
    	
        return titles;
    }

    public String getTags() {
        return tags;
    }

    public String getStatus() {
        return status;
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

