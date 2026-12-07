package use_case.pull_requests;

import entity.PullRequest;
import use_case.DataAccessException;

import java.util.List;

/**
 * Data access interface for Pull Request UC
 */
public interface PullRequestDataAccessInterface {
    List<PullRequest> getOpenPullRequests(String owner, String repoName) throws DataAccessException;
}
