package use_case.search_repository;

import data_access.InMemorySearchRepositoryDataAccessObject;
import interface_adapter.search_repository.SearchRepositoryPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchRepositoryInteractorTest {
    SearchRepositoryInputBoundary searchRepositoryInputBoundary;
    InMemorySearchRepositoryDataAccessObject searchRepositoryDataAccessInterface;
    SearchRepositoryOutputBoundary presenter;
    SelectRepositoryViewModel selectRepositoryViewModel;

    @BeforeEach
    void setup() {
        searchRepositoryDataAccessInterface = new InMemorySearchRepositoryDataAccessObject(
                List.of(
                        new SearchRepositoryResult("jaandersonck", "team-project"),
                        new SearchRepositoryResult("paul", "some-project")
                )
        );
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        presenter = new SearchRepositoryPresenter(selectRepositoryViewModel);
        searchRepositoryInputBoundary = new SearchRepositoryInteractor(searchRepositoryDataAccessInterface, presenter);
    }

    @Test
    void searchTermMatchesTest() {
        searchRepositoryInputBoundary.execute(new SearchRepositoryInputData("team"));

        assertEquals("", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of("jaandersonck/team-project"), selectRepositoryViewModel.getState().getRepositories());
    }

    @Test
    void searchTermMatchesSeveralTest() {
        searchRepositoryInputBoundary.execute(new SearchRepositoryInputData("project"));

        assertEquals("", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of("jaandersonck/team-project", "paul/some-project"),
                selectRepositoryViewModel.getState().getRepositories());
    }

    @Test
    void searchTermNoMatchesTest() {
        searchRepositoryInputBoundary.execute(new SearchRepositoryInputData("nothing matches this"));

        // the case of no matches is still a successful search, just with an empty list
        assertEquals("", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of(), selectRepositoryViewModel.getState().getRepositories());
    }

    @Test
    void emptySearchTermFetchesAccessibleRepositoriesTest() {
        // a stub whose two methods return different lists, so we can tell which one was called
        RecordingDataAccessObject dataAccessObject = new RecordingDataAccessObject();
        SearchRepositoryInputBoundary interactor = new SearchRepositoryInteractor(dataAccessObject, presenter);

        interactor.execute(new SearchRepositoryInputData(""));

        assertEquals("", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of("me/accessible-repo"), selectRepositoryViewModel.getState().getRepositories());
        assertNull(dataAccessObject.searchedTerm);
    }

    @Test
    void blankSearchTermFetchesAccessibleRepositoriesTest() {
        RecordingDataAccessObject dataAccessObject = new RecordingDataAccessObject();
        SearchRepositoryInputBoundary interactor = new SearchRepositoryInteractor(dataAccessObject, presenter);

        // whitespace only is trimmed down to an empty term
        interactor.execute(new SearchRepositoryInputData("   "));

        assertEquals("", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of("me/accessible-repo"), selectRepositoryViewModel.getState().getRepositories());
        assertNull(dataAccessObject.searchedTerm);
    }

    @Test
    void searchTermIsTrimmedTest() {
        RecordingDataAccessObject dataAccessObject = new RecordingDataAccessObject();
        SearchRepositoryInputBoundary interactor = new SearchRepositoryInteractor(dataAccessObject, presenter);

        interactor.execute(new SearchRepositoryInputData("  team  "));

        assertEquals("", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of("someone/searched-repo"), selectRepositoryViewModel.getState().getRepositories());
        assertEquals("team", dataAccessObject.searchedTerm);
    }

    @Test
    void nullInputDataTest() {
        searchRepositoryInputBoundary.execute(null);

        assertEquals("Search term cannot be null!", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of(), selectRepositoryViewModel.getState().getRepositories());
    }

    @Test
    void nullSearchTermTest() {
        searchRepositoryInputBoundary.execute(new SearchRepositoryInputData(null));

        assertEquals("Search term cannot be null!", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of(), selectRepositoryViewModel.getState().getRepositories());
    }

    @Test
    void searchTermDataAccessExceptionTest() {
        searchRepositoryDataAccessInterface.setShouldFail(true);

        searchRepositoryInputBoundary.execute(new SearchRepositoryInputData("team"));

        assertEquals("Could not search repositories: Simulated GitHub API failure.",
                selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of(), selectRepositoryViewModel.getState().getRepositories());
    }

    @Test
    void accessibleRepositoriesDataAccessExceptionTest() {
        searchRepositoryDataAccessInterface.setShouldFail(true);

        searchRepositoryInputBoundary.execute(new SearchRepositoryInputData(""));

        assertEquals("Could not search repositories: Simulated GitHub API failure.",
                selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(List.of(), selectRepositoryViewModel.getState().getRepositories());
    }

    /**
     * A data access object which explicitly defines a set of user repos and a set of results for an
     * arbitrary term. Notably, getRepositoriesByTerm tracks the term so that we can track that it was
     * passed correctly by the interactor.
     */
    private static class RecordingDataAccessObject implements SearchRepositoryDataAccessInterface {
        String searchedTerm;

        @Override
        public List<SearchRepositoryResult> getAccessibleRepositories() throws DataAccessException {
            return List.of(new SearchRepositoryResult("me", "accessible-repo"));
        }

        @Override
        public List<SearchRepositoryResult> getRepositoriesByTerm(String term) throws DataAccessException {
            searchedTerm = term;
            return List.of(new SearchRepositoryResult("someone", "searched-repo"));
        }
    }
}
