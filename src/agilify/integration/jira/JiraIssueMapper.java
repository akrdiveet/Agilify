package agilify.integration.jira;

import agilify.UserStoryModel;

public class JiraIssueMapper {

    // If your Story Points field id is different, change this value.
    // For example: "customfield_10016" or "customfield_10026".
    private static final String STORY_POINTS_FIELD_ID = "customfield_10016";

    public static String toIssueJson(UserStoryModel story, JiraConfig cfg) {

        String projectKey = escape(storySafe(cfg.getProjectKey()));
        String summary    = escape(storySafe(story.getTitle()));
        String labelsJson = buildLabels(story.getTags());
        String descriptionDoc = buildDescriptionADF(story); // ADF JSON object (not quoted)

        int storyPoints = story.getEffortLevel(); // EffortLevel in your app

        StringBuilder sb = new StringBuilder();
        sb.append("{\"fields\":{");

        // project
        sb.append("\"project\":{\"key\":\"").append(projectKey).append("\"}");

        // summary
        sb.append(",\"summary\":\"").append(summary).append("\"");

        // issue type
        sb.append(",\"issuetype\":{\"name\":\"Story\"}");
        
        // Priority
        if (story.getPriority() != null && !story.getPriority().isBlank()) {
            sb.append(",\"priority\":{\"name\":\"")
              .append(escape(story.getPriority()))
              .append("\"}");
        }

        // description as Atlassian Document Format (ADF)
        sb.append(",\"description\":").append(descriptionDoc);

        // labels (tags)
        if (!"[]".equals(labelsJson)) {
            sb.append(",\"labels\":").append(labelsJson);
        }

        // story points (custom field)
        if (storyPoints > 0 && STORY_POINTS_FIELD_ID != null && !STORY_POINTS_FIELD_ID.isBlank()) {
            sb.append(",\"").append(STORY_POINTS_FIELD_ID).append("\":").append(storyPoints);
        }

        sb.append("}}");
        return sb.toString();
    }

    private static String storySafe(String s) {
        return s == null ? "" : s;
    }

    /**
     * Build description in Atlassian Document Format (ADF)
     * All your fields go into one big text block.
     */
    private static String buildDescriptionADF(UserStoryModel s) {
        StringBuilder text = new StringBuilder();

        // Description
        if (s.getDescription() != null && !s.getDescription().isBlank()) {
            text.append("Description:\n").append(s.getDescription()).append("\n\n");
        }

        // Acceptance Test
        if (s.getUserAcceptanceTest() != null && !s.getUserAcceptanceTest().isBlank()) {
            text.append("Acceptance Test:\n").append(s.getUserAcceptanceTest()).append("\n\n");
        }

        // Business Value
        text.append("Business Value: ").append(s.getBusinessValue()).append("\n");

        // Effort Level
        text.append("Effort Level (Story Points): ").append(s.getEffortLevel()).append("\n");

        // Dependencies
        if (s.getDependencies() != null && !s.getDependencies().isBlank()) {
            text.append("\nDependencies:\n").append(s.getDependencies()).append("\n");
        }

        // Linked Sessions (optional)
        if (s.getLinkedSessions() != null && !s.getLinkedSessions().isBlank()) {
            text.append("\nLinked Storming Sessions IDs: ")
                .append(s.getLinkedSessions())
                .append("\n");
        }

        text.append("\n(Exported from Agilify)");

        // Escape only for ADF text node
        String escapedText = escape(text.toString());

        // Return a MINIMAL, one-line ADF JSON object (Jira likes this)
        return "{\"type\":\"doc\",\"version\":1,\"content\":[{\"type\":\"paragraph\",\"content\":[{\"type\":\"text\",\"text\":\""
                + escapedText
                + "\"}]}]}";
    }

    /**
     * Build Jira labels from tags ("tag1, tag2" -> ["tag1","tag2"])
     */
    private static String buildLabels(String tags) {
        if (tags == null || tags.isBlank()) return "[]";

        String[] parts = tags.split(",");
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (String raw : parts) {
            String t = raw.trim();
            if (t.isEmpty()) continue;

            if (!first) sb.append(",");
            sb.append("\"").append(escape(t)).append("\"");
            first = false;
        }

        sb.append("]");
        return sb.toString();
    }

    /**
     * Basic escape for JSON string values:
     * - backslash
     * - double quote
     * - newlines -> \n
     */
    private static String escape(String s) {
        if (s == null) return "";
        return s
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
}
