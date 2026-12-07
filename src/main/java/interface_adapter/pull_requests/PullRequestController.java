package interface_adapter.pull_requests;

import use_case.pull_requests.PullRequestInputBoundary;
import use_case.pull_requests.PullRequestInputData;

/**
 * Controller for Pull Request UC
 */
public class PullRequestController {

    private final PullRequestInputBoundary pullRequestInteractor;

    public PullRequestController(
            PullRequestInputBoundary pullRequestInteractor) {
        this.pullRequestInteractor = pullRequestInteractor;
    }

    /**
     * Executes the Pull Request UC
     */
    public void execute(String owner, String repoName) {
        final PullRequestInputData inputData =
                new PullRequestInputData(owner, repoName);

        pullRequestInteractor.execute(inputData);
    }
}
