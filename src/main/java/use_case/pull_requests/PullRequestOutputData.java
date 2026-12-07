package use_case.pull_requests;

/**
 * Output Data for the Pull Requests Use Case.
 */
public class PullRequestOutputData {

    private final String title;
    private final int number;
    private final String user;
    private final String body;
    private final long ageInDays;
    private final boolean draft;

    /**
     * Creates the output data for one pull request.
     * @param title the pull request's title
     * @param number the pull request's number, as shown on GitHub
     * @param user the username of the user who opened the pull request
     * @param body the pull request's description
     * @param ageInDays the age of the pull request in days
     * @param draft whether the pull request is a draft
     */
    public PullRequestOutputData(String title, int number,
                                 String user, String body,
                                 long ageInDays, boolean draft) {
        this.title = title;
        this.number = number;
        this.user = user;
        this.body = body;
        this.ageInDays = ageInDays;
        this.draft = draft;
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

    /**
     * Returns the age of the pull request in days.
     * @return the age in days
     */
    public long getAgeInDays() {
        return ageInDays;
    }

    /**
     * Returns whether the pull request is a draft.
     * @return true if the pull request is a draft
     */
    public boolean isDraft() {
        return draft;
    }
}
