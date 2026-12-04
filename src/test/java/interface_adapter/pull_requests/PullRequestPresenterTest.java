package interface_adapter.pull_requests;

import org.junit.jupiter.api.Test;
import use_case.pull_requests.PullRequestOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PullRequestPresenterTest {
    private final PullRequestsViewModel viewModel = new PullRequestsViewModel();
    private final PullRequestPresenter presenter = new PullRequestPresenter(viewModel);
    private final PullRequestOutputData draft =
            new PullRequestOutputData("Add search", 17, "alice", "Adds a search box", 8, true);

    @Test
    void failedRefreshClearsPreviousRowsAndShowsError() {
        presenter.prepareSuccessView(List.of(draft));
        assertEquals(1, viewModel.getState().getPullRequests().size());

        presenter.prepareFailView("GitHub unavailable");

        assertTrue(viewModel.getState().getPullRequests().isEmpty());
        assertEquals("GitHub unavailable", viewModel.getState().getErrorMessage());
    }

    @Test
    void displaysEachPullRequestsMetadataAndDraftStatusInItsOwnRow() {
        PullRequestOutputData ready =
                new PullRequestOutputData("Fix login", 23, "bob", "Handles expired sessions", 2, false);

        presenter.prepareSuccessView(List.of(draft, ready));

        List<PullRequestRow> rows = viewModel.getState().getPullRequests();
        assertEquals(2, rows.size());
        assertEquals("#17 - Add search", rows.get(0).getTitleBar());
        assertEquals("Author: alice | Age: 8 days | Draft: Yes", rows.get(0).getBody());
        assertEquals("#23 - Fix login", rows.get(1).getTitleBar());
        assertEquals("Author: bob | Age: 2 days | Draft: No", rows.get(1).getBody());
    }
}
