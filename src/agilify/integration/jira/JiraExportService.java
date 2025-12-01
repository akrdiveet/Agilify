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

    private boolean isSprintReady(UserStoryModel s) {
        String status = s.getStatus();
        return status != null && status.equalsIgnoreCase("Sprint Ready");
    }
}
