package agilify.integration.jira;

public class ExportResult {
    public final int localId;      
    public final boolean success;
    public final String jiraKey;   
    public final int httpStatus;   
    public final String message;   

    public ExportResult(int localId, boolean success,
                        String jiraKey, int httpStatus, String message) {
        this.localId = localId;
        this.success = success;
        this.jiraKey = jiraKey;
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
