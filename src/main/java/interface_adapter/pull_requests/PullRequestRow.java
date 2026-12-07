package interface_adapter.pull_requests;

/**
 * Represents a pull request displayed in the view
 */
public class PullRequestRow {

    private final String titleBar;
    private final String body;

    public PullRequestRow(String titleBar, String body) {
        this.titleBar = titleBar;
        this.body = body;
    }

    public String getTitleBar() {
        return titleBar;
    }

    public String getBody() {
        return body;
    }
}
