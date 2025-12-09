package agilify;

public class Session {
    public int id;
    public String title;
    public String description;
    public String tags;
    public String createdDate;

    public Session(int id, String title, String description, String tags, String createdDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.createdDate = createdDate;
    }
}
