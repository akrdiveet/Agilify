package agilify;

public class StoryListItem {
	public int id;
    public String title;

    public StoryListItem(int id, String title) {
        this.id = id;
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}
