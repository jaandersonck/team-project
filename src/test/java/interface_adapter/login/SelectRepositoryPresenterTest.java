package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.select_repository.RepositorySelectedState;
import interface_adapter.select_repository.RepositorySelectedViewModel;
import interface_adapter.select_repository.SelectRepositoryPresenter;
import interface_adapter.select_repository.SelectRepositoryState;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.select_repository.SelectRepositoryOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class SelectRepositoryPresenterTest {

    private ViewManagerModel viewManagerModel;
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private RepositorySelectedViewModel repositorySelectedViewModel;
    private List<String> events;
    private SelectRepositoryPresenter presenter;

    @BeforeEach
    void setUp() {
        viewManagerModel = new ViewManagerModel();
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        repositorySelectedViewModel = new RepositorySelectedViewModel();
        events = new ArrayList<>();

        viewManagerModel.addListener(() ->
                events.add("view changed: " + viewManagerModel.getCurrentViewName()));
        selectRepositoryViewModel.addListener(() ->
                events.add("select repository state"));
        repositorySelectedViewModel.addListener(() ->
                events.add("repository selected state"));

        presenter = new SelectRepositoryPresenter(
                selectRepositoryViewModel,
                repositorySelectedViewModel,
                viewManagerModel
        );
    }

    private static SelectRepositoryOutputData sampleRepo() {
        return new SelectRepositoryOutputData("paul100", "team-project");
    }

    @Test
    void successSetsSelectedRepository() {
        presenter.prepareSuccessView(sampleRepo());

        assertEquals("paul100/team-project", repositorySelectedViewModel.getState().getRepository());
    }

    @Test
    void successClearsSelectRepositoryState() {
        SelectRepositoryState state = selectRepositoryViewModel.getState();
        state.setUsername("paul100");
        state.setRepositoryError("old error");

        presenter.prepareSuccessView(sampleRepo());

        SelectRepositoryState cleared = selectRepositoryViewModel.getState();
        assertNull(cleared.getUsername());
        assertNull(cleared.getRepositoryError());
    }

    @Test
    void successSwitchesToRepositorySelectedViewInOrder() {
        presenter.prepareSuccessView(sampleRepo());

        assertEquals(RepositorySelectedViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
        assertTrue(events.contains("view changed: " + RepositorySelectedViewModel.VIEW_NAME));
        assertEquals(
                List.of(
                        "repository selected state",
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
        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewName());
        assertEquals(List.of("select repository state"), events);
    }
}
