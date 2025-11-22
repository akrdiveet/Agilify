package agilify;

import java.time.LocalDateTime;

public class StormingSessionModel {
	private final int id;
    private final String title;
    private final String description;
    private final String tags;
    private final LocalDateTime creationDate;
    
    public StormingSessionModel(int id, String title, String description, String tags, LocalDateTime creationDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.creationDate = creationDate;
    }
    
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTags() {
        return tags;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    @Override
    public String toString() {
        // JList will use this for display — show the title.
        return title;
    }
}
