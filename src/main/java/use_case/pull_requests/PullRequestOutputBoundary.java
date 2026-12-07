package use_case.pull_requests;

import java.util.List;

/**
 * Output boundary for Pull Request UC
 */
public interface PullRequestOutputBoundary {

    void prepareSuccessView(List<PullRequestOutputData> outputData);

    void prepareFailView(String error);
}
