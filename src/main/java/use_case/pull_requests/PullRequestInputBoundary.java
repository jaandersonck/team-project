package use_case.pull_requests;

/**
 * Input boundary for Pull Request UC
 */
public interface PullRequestInputBoundary {

    void execute(PullRequestInputData inputData);
}
