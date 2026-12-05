package interface_adapter.select_repository;

import interface_adapter.ViewManagerModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.select_repository.SelectRepositoryOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SelectRepositoryPresenterTest {

    private ViewManagerModel viewManagerModel;
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private List<String> events;
    private SelectRepositoryPresenter presenter;

    @BeforeEach
    void setUp() {
        viewManagerModel = new ViewManagerModel();
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        RepositorySelectedViewModel selected = new RepositorySelectedViewModel();
        events = new ArrayList<>();
        selected.addListener(() -> events.add("selected: " + selected.getState().getRepository()));

        viewManagerModel.addListener(() ->
                events.add("view changed: " + viewManagerModel.getCurrentViewState()));
        selectRepositoryViewModel.addListener(() ->
                events.add("select repository state"));

        presenter = new SelectRepositoryPresenter(
                selectRepositoryViewModel,
                selected,
                viewManagerModel
        );
    }

    private static SelectRepositoryOutputData sampleRepo() {
        return new SelectRepositoryOutputData("paul100", "team-project");
    }

    @Test
    void successClearsSelectRepositoryState() {
        SelectRepositoryState state = selectRepositoryViewModel.getState();
        state.setUsername("paul100");
        state.setRepositoryError("old error");

        presenter.prepareSuccessView(sampleRepo());

        SelectRepositoryState cleared = selectRepositoryViewModel.getState();
        assertEquals("paul100", cleared.getUsername());
        assertNull(cleared.getRepositoryError());
    }

    @Test
    void successPublishesSelectedRepositoryAndOpensPullRequests() {
        presenter.prepareSuccessView(sampleRepo());

        assertEquals(RepositorySelectedViewModel.VIEW_NAME, viewManagerModel.getCurrentViewState());
        assertEquals(
                List.of(
                        "selected: paul100/team-project",
                        "select repository state",
                        "view changed: " + RepositorySelectedViewModel.VIEW_NAME
                ),
                events
        );
    }

    @Test
    void failSetsErrorAndKeepsSelectRepositoryView() {
        viewManagerModel.setState(SelectRepositoryViewModel.SELECT_REPOSITORY);
        events.clear();

        presenter.prepareFailView("Could not load repository.");

        assertEquals("Could not load repository.", selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewState());
        assertEquals(List.of("select repository state"), events);
    }
}
