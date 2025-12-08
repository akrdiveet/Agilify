package agilify.integration.jira;
import agilify.DBHelper;
import agilify.UserStoryModel;

import java.util.ArrayList;
import java.util.List;
public class JiraExportService {
    private final JiraConfig cfg;
    private final JiraClient client;

    public JiraExportService(JiraConfig cfg) {
        this.cfg = cfg;
        this.client = new JiraClient(cfg);
    }

   
    public List<ExportResult> exportSprintReady() {
        List<UserStoryModel> all = DBHelper.getUserStories();
        List<ExportResult> results = new ArrayList<>();

        for (UserStoryModel story : all) {
            if (!isSprintReady(story)) continue;

            String json = JiraIssueMapper.toIssueJson(story, cfg);
            ExportResult result = client.createIssue(json, story.getId());
            results.add(result);
        }
        return results;
    }
    public ExportResult exportSprintReadySingle(UserStoryModel story, String jsonPayload) {
        return client.createIssue(jsonPayload, story.getId());
    }

    private boolean isSprintReady(UserStoryModel s) {
        String status = s.getStatus();
        return status != null && status.equalsIgnoreCase("Sprint Ready");
    }
}
//package agilify.integration.jira;
//
//import agilify.DBHelper;
//import agilify.UserStoryModel;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class JiraExportService {
//    private final JiraConfig cfg;
//    private final JiraClient client;
//
//    public JiraExportService(JiraConfig cfg) {
//        this.cfg = cfg;
//        this.client = new JiraClient(cfg);
//    }
//
//    /**
//     * Export all user stories whose Status == "Sprint Ready".
//     * This is what the real app / UI will use.
//     */
//    public List<ExportResult> exportSprintReady() {
//        List<UserStoryModel> all = DBHelper.getUserStories();
//        List<ExportResult> results = new ArrayList<>();
//
//        for (UserStoryModel story : all) {
//            if (!isSprintReady(story)) {
//                continue;
//            }
//
//            // reuse the single-story export logic
//            ExportResult result = exportSingleStory(story);
//            results.add(result);
//        }
//        return results;
//    }
//
//    /**
//     * Export exactly ONE user story to Jira.
//     * This is what TestExport.java calls so you can test without the app UI.
//     */
//    public ExportResult exportSingleStory(UserStoryModel story) {
//        // Map our story to Jira JSON
//        String json = JiraIssueMapper.toIssueJson(story, cfg);
//        // Send the JSON to Jira
//        return client.createIssue(json, story.getId());
//    }
//
//    private boolean isSprintReady(UserStoryModel s) {
//        String status = s.getStatus();
//        if (status == null) return false;
//        // allow "Sprint Ready" or "SprintReady"
//        return status.replace(" ", "").equalsIgnoreCase("SprintReady");
//    }
//}
