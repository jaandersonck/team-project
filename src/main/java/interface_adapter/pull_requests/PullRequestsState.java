package interface_adapter.pull_requests;

import java.util.ArrayList;
import java.util.List;

/**
 * State for the Pull Requests ViewModel.
 */
public class PullRequestsState {

    private List<PullRequestRow> pullRequests = new ArrayList<>();
    private String errorMessage = "";

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public List<PullRequestRow> getPullRequests() {
        return pullRequests;
    }

    public void setPullRequests(List<PullRequestRow> pullRequests) {
        this.pullRequests = pullRequests;
    }
}
