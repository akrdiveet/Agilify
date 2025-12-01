package agilify.integration.jira;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class JiraClient {
    private final JiraConfig cfg;
    private final HttpClient http = HttpClient.newHttpClient();

    public JiraClient(JiraConfig cfg) {
        this.cfg = cfg;
    }

    public ExportResult createIssue(String jsonPayload, int localId) {
        if (!cfg.isValid()) {
            return new ExportResult(localId, false, null, -1, "Invalid Jira configuration");
        }

        try {
            String url = cfg.getBaseUrl();
            if (!url.endsWith("/")) url += "/";
            url += "rest/api/3/issue";

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", cfg.basicAuthHeader())
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            int status = resp.statusCode();
            String body = resp.body();

            if (status == 201 || status == 200) {
                String key = extractKey(body);
                return new ExportResult(localId, true, key, status, "Created");
            } else {
                return new ExportResult(localId, false, null, status, body);
            }

        } catch (Exception ex) {
            return new ExportResult(localId, false, null, -1, ex.getMessage());
        }
    }

    private static String extractKey(String json) {
        if (json == null) return null;
        int i = json.indexOf("\"key\"");
        if (i < 0) return null;
        int colon = json.indexOf(':', i);
        int q1 = json.indexOf('"', colon + 1);
        int q2 = json.indexOf('"', q1 + 1);
        if (q1 < 0 || q2 < 0) return null;
        return json.substring(q1 + 1, q2);
    }
}
