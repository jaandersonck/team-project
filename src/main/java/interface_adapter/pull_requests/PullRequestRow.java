package interface_adapter.pull_requests;

/**
 * Representation of a pull request for the view model.
 */
public class PullRequestRow {
    private String titleBar;
    private String body;

    public String getTitleBar() {
        return titleBar;
    }

    public String getBody() {
        return body;
    }
}
