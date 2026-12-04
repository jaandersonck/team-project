package use_case.search_repository;

import data_access.InMemorySearchRepositoryDataAccessObject;
import interface_adapter.search_repository.SearchRepositoryPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchRepositoryResultsTest {
    private final SelectRepositoryViewModel viewModel = new SelectRepositoryViewModel();
    private final InMemorySearchRepositoryDataAccessObject repositories =
            new InMemorySearchRepositoryDataAccessObject(List.of(
                    new SearchRepositoryResult("alice", "planner"),
                    new SearchRepositoryResult("bob", "planner"),
                    new SearchRepositoryResult("carol", "calendar")));
    private final SearchRepositoryInteractor search =
            new SearchRepositoryInteractor(repositories, new SearchRepositoryPresenter(viewModel));

    @Test
    void distinguishesRepositoriesWithTheSameNameByOwner() {
        search.execute(new SearchRepositoryInputData("planner"));

        List<String> results = viewModel.getState().getRepositories();
        assertEquals(List.of("alice/planner", "bob/planner"), results);
    }

    @Test
    void notifiesListenerOnceWithUpdatedSearchResults() {
        List<List<String>> notifications = new ArrayList<>();
        viewModel.addListener(() -> notifications.add(List.copyOf(viewModel.getState().getRepositories())));

        search.execute(new SearchRepositoryInputData("calendar"));

        assertEquals(List.of(List.of("carol/calendar")), notifications);
    }
}
