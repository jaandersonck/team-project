package use_case.pull_requests;

/**
 * Input data for Pull Request UC
 */
public class PullRequestInputData {

    private final String owner;
    private final String repoName;

    public PullRequestInputData(String owner, String repoName) {
        this.owner = owner;
        this.repoName = repoName;
    }

    public String getOwner() {
        return owner;
    }

    public String getRepoName() {
        return repoName;
    }
}
