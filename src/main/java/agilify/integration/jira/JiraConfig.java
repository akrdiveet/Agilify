package agilify.integration.jira;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
//public class JiraConfig {
//    private final String baseUrl;     
//    private final String projectKey;  
//    private final String userEmail;   
//    private final String apiToken;    
//
//    public JiraConfig(String baseUrl, String projectKey, String userEmail, String apiToken) {
//        this.baseUrl = baseUrl;
//        this.projectKey = projectKey;
//        this.userEmail = userEmail;
//        this.apiToken = apiToken;
//    }
//
//    public String getBaseUrl()   { return baseUrl; }
//    public String getProjectKey(){ return projectKey; }
//    public String getUserEmail() { return userEmail; }
//    public String getApiToken()  { return apiToken; }
//
//    public boolean isValid() {
//        return notBlank(baseUrl) && notBlank(projectKey)
//            && notBlank(userEmail) && notBlank(apiToken);
//    }
//
//    private boolean notBlank(String s) {
//        return s != null && !s.isBlank();
//    }
//
//    public String basicAuthHeader() {
//        String raw = userEmail + ":" + apiToken;
//        String encoded = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
//        return "Basic " + encoded;
//    }
//}
public class JiraConfig {

    private final String baseUrl;           // e.g. https://asu-team-ch.atlassian.net
    private final String projectKey;        // e.g. SCRUM
    private final String userEmail;         // your Jira login email
    private final String apiToken;          // Jira API token
    private final String storyPointsFieldId; // e.g. "customfield_10016"

    public JiraConfig(String baseUrl,
                      String projectKey,
                      String userEmail,
                      String apiToken,
                      String storyPointsFieldId) {
        this.baseUrl = baseUrl;
        this.projectKey = projectKey;
        this.userEmail = userEmail;
        this.apiToken = apiToken;
        this.storyPointsFieldId = storyPointsFieldId;
    }

    public String getBaseUrl()          { return baseUrl; }
    public String getProjectKey()       { return projectKey; }
    public String getUserEmail()        { return userEmail; }
    public String getApiToken()         { return apiToken; }
    public String getStoryPointsFieldId(){ return storyPointsFieldId; }

    public boolean isValid() {
        return notBlank(baseUrl)
            && notBlank(projectKey)
            && notBlank(userEmail)
            && notBlank(apiToken);
    }

    private boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    public String basicAuthHeader() {
        String raw = userEmail + ":" + apiToken;
        String encoded = Base64.getEncoder()
                               .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }
}