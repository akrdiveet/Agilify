package agilify.integration.jira;
import agilify.UserStoryModel;

public class JiraIssueMapper {
    public static String toIssueJson(UserStoryModel story, JiraConfig cfg) {

        String summary = escape(story.getTitle());
        String description = buildDescription(story);
        String labelsJson = buildLabels(story.getTags());
        
        return """
            {
              "fields": {
                "project": { "key": "%s" },
                "summary": "%s",
                "description": "%s",
                "issuetype": { "name": "Story" },
                "labels": %s ,
               
              }
            }
            """.formatted(
                escape(cfg.getProjectKey()),
                summary,
                description,
                labelsJson
        );
    }

    private static String buildDescription(UserStoryModel s) {
        StringBuilder sb = new StringBuilder();
        if (s.getDescription() != null) {
            sb.append(s.getDescription());
        }
        if (s.getUserAcceptanceTest() != null && !s.getUserAcceptanceTest().isBlank()) {
            sb.append("\n\nAcceptance Test:\n").append(s.getUserAcceptanceTest());
        }
        if (s.getDependencies() != null && !s.getDependencies().isBlank()) {
            sb.append("\n\nDependencies:\n").append(s.getDependencies());
        }
        if (s.getLinkedSessions() != null && !s.getLinkedSessions().isBlank()) {
            sb.append("\n\nLinked Storming Sessions IDs: ").append(s.getLinkedSessions());
        }
        sb.append("\n\n(Exported from Agilify)");
        return escape(sb.toString());
    }

    private static String buildLabels(String tags) {
        if (tags == null || tags.isBlank()) return "[]";
        String[] parts = tags.split(",");
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String raw : parts) {
            String t = raw.trim();
            if (t.isEmpty()) continue;
            if (!first) sb.append(", ");
            sb.append("\"").append(escape(t)).append("\"");
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
}
