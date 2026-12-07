package interface_adapter.pull_requests;

import java.util.ArrayList;
import java.util.List;

import use_case.pull_requests.PullRequestOutputBoundary;
import use_case.pull_requests.PullRequestOutputData;

/**
 * Presenter for Pull Request UC
 */
public class PullRequestPresenter implements PullRequestOutputBoundary {

    private final PullRequestsViewModel viewModel;

    public PullRequestPresenter(PullRequestsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(List<PullRequestOutputData> outputData) {

        final List<PullRequestRow> rows = new ArrayList<>();

        for (PullRequestOutputData pr : outputData) {

            final String titleBar = "#" + pr.getNumber() + " - " + pr.getTitle();

            final String body = "Author: " + pr.getUser()
                    + " | Age: " + pr.getAgeInDays() + " days"
                    + " | Draft: " + (pr.isDraft() ? "Yes" : "No");

            rows.add(new PullRequestRow(titleBar, body));
        }

        final PullRequestsState state = viewModel.getState();

        state.setPullRequests(rows);
        state.setErrorMessage("");

        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {

        final PullRequestsState state = viewModel.getState();

        state.setPullRequests(new ArrayList<>());
        state.setErrorMessage(error);

        viewModel.notifyStateChanged();
    }
}
