package use_case.search_repository;

import data_access.InMemorySearchRepositoryDataAccessObject;
import interface_adapter.search_repository.SearchRepositoryPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchRepositoryRetryTest {
    private final SelectRepositoryViewModel viewModel = new SelectRepositoryViewModel();
    private final InMemorySearchRepositoryDataAccessObject repositories =
            new InMemorySearchRepositoryDataAccessObject(List.of(new SearchRepositoryResult("team", "planner")));
    private final SearchRepositoryInteractor search =
            new SearchRepositoryInteractor(repositories, new SearchRepositoryPresenter(viewModel));

    @Test
    void successfulRetryShowsMatchesAndClearsEarlierError() {
        SearchRepositoryInputData query = new SearchRepositoryInputData("planner");
        repositories.setShouldFail(true);
        search.execute(query);
        assertEquals("Could not search repositories: Simulated GitHub API failure.",
                viewModel.getState().getRepositoryError());

        repositories.setShouldFail(false);
        search.execute(query);

        assertEquals(List.of("team/planner"), viewModel.getState().getRepositories());
        assertEquals("", viewModel.getState().getRepositoryError());
    }

    @Test
    void queryWithNoMatchesClearsEarlierResults() {
        search.execute(new SearchRepositoryInputData("planner"));
        assertEquals(List.of("team/planner"), viewModel.getState().getRepositories());

        search.execute(new SearchRepositoryInputData("calendar"));

        assertEquals(List.of(), viewModel.getState().getRepositories());
        assertEquals("", viewModel.getState().getRepositoryError());
    }
}
