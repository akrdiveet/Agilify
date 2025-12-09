package agilify;

public class UserStoryCommentModel {
    private final int id;
    private final int storyId;
    private final int userId;
    private final String comment;
    private final String creationDate;
    private final String lastUpdatedDate;

    public UserStoryCommentModel(int id, int storyId, int userId, String comment, String creationDate, String lastUpdatedDate) {
        this.id = id;
        this.storyId = storyId;
        this.userId = userId;
        this.comment = comment;
        this.creationDate = creationDate;
        this.lastUpdatedDate = lastUpdatedDate;
    }

    public int getId() { return id; }
    public int getStoryId() { return storyId; }
    public int getUserId() { return userId; }
    public String getComment() { return comment; }
    public String getCreationDate() { return creationDate; }
    public String getLastUpdatedDate() { return lastUpdatedDate; }
}
