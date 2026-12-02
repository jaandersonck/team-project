package interface_adapter.search_repository;
import interface_adapter.select_repository.SelectRepositoryState;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.search_repository.SearchRepositoryOutputBoundary;
import use_case.search_repository.SearchRepositoryOutputData;
import use_case.search_repository.SearchRepositoryResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SearchRepositoryPresenterTest {
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private SearchRepositoryOutputBoundary searchRepositoryPresenter;
    // how many times the view model notified its listeners
    private int stateChangedCount;

    @BeforeEach
    void setUp() {
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        selectRepositoryViewModel.getState().setUsername("paul");

        stateChangedCount = 0;
        selectRepositoryViewModel.addListener(() -> stateChangedCount++);

        searchRepositoryPresenter = new SearchRepositoryPresenter(selectRepositoryViewModel);
    }

    @Test
    void testSuccessView() {
        // suppose we received this outputdata from the interactor making a search
        SearchRepositoryOutputData outputData = new SearchRepositoryOutputData(List.of(
                new SearchRepositoryResult("paul", "repo1"),
                new SearchRepositoryResult("octocat", "repo2")));

        SelectRepositoryState selectRepositoryState = selectRepositoryViewModel.getState();

        // suppose the interactor ran with success:
        searchRepositoryPresenter.prepareSuccessView(outputData);

        // confirm that repo results were added to the list in state,
        // and that no error is onscreen, logically, since we supposedly succeeded
        assertEquals(List.of(
                "paul/repo1", "octocat/repo2"
        ), selectRepositoryState.getRepositories());
        assertEquals("", selectRepositoryState.getRepositoryError());
    }

    @Test
    void testFailView() {
        SelectRepositoryState selectRepositoryState = selectRepositoryViewModel.getState();

        String errorMessage = "Could not search repositories.";
        // suppose the interactor ran and failed:
        searchRepositoryPresenter.prepareFailView(errorMessage);

        assertEquals(errorMessage, selectRepositoryState.getRepositoryError());
    }

}
