package use_case.pull_requests;


/**
 * Output Data for the Pull Requests Use Case
 */
public class PullRequestOutputData {

    private final String title;
    private final int number;
    private final String user;
    private final String body;

    /**
     * Creates the output data for one pull request.
     * @param title the pull request's title
     * @param number the pull request's number, as shown on GitHub
     * @param user the username of the user who opened the pull request
     * @param body the pull request's description
     */
    public PullRequestOutputData(String title, int number, String user, String body) {
        this.title = title;
        this.number = number;
        this.user = user;
        this.body = body;
    }

    /**
     * Returns the pull request's title.
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the pull request's number, as shown on GitHub.
     * @return the pull request number
     */
    public int getNumber() {
        return number;
    }

    /**
     * Returns the username of the user who opened the pull request.
     * @return the username
     */
    public String getUser() {
        return user;
    }

    /**
     * Returns the pull request's description.
     * @return the body
     */
    public String getBody() {
        return body;
    }
}
