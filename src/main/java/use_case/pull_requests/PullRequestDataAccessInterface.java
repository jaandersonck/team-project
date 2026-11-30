package use_case.pull_requests;

import entity.PullRequest;
import use_case.DataAccessException;

import java.util.List;

public interface PullRequestDataAccessInterface {
    public List<PullRequest> getOpenPullRequests() throws DataAccessException;
}
