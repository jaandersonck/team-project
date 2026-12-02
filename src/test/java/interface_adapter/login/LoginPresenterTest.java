package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.login.LoginOutputData;
import use_case.search_repository.SearchRepositoryInputBoundary;
import use_case.search_repository.SearchRepositoryInputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoginPresenterTest {

    private ViewManagerModel viewManagerModel;
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private LoginViewModel loginViewModel;
    private List<SearchRepositoryInputData> searches;
    // records the order things happen in across the view models and the search controller
    private List<String> events;
    private LoginPresenter presenter;

    @BeforeEach
    void setUp() {
        // viewManager starts with an empty view name
        viewManagerModel = new ViewManagerModel();
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        loginViewModel = new LoginViewModel();
        searches = new ArrayList<>();
        events = new ArrayList<>();

        viewManagerModel.addListener(() -> events.add("view changed: " + viewManagerModel.getCurrentViewName()));
        selectRepositoryViewModel.addListener(() ->
                events.add("select repository state: " + selectRepositoryViewModel.getState().getUsername()));
        loginViewModel.addListener(() -> events.add("login state"));

        // controller with a fake interactor, records the requests it receives
        SearchRepositoryController searchRepositoryController =
                new SearchRepositoryController(new RecordingSearchInteractor(searches, events));

        presenter = new LoginPresenter(viewManagerModel, selectRepositoryViewModel,
                loginViewModel, searchRepositoryController);
    }

    /**
     * A fake search repository interactor. Logs requests it gets to the event list, so we can check if
     * methods are being called and in the right order.
     */
    private static class RecordingSearchInteractor implements SearchRepositoryInputBoundary {
        private final List<SearchRepositoryInputData> searches;
        private final List<String> events;

        RecordingSearchInteractor(List<SearchRepositoryInputData> searches, List<String> events) {
            this.searches = searches;
            this.events = events;
        }

        @Override
        public void execute(SearchRepositoryInputData inputData) {
            searches.add(inputData);
            events.add("search: '" + inputData.getSearchTerm() + "'");
        }
    }

    private static LoginOutputData paul() {
        return new LoginOutputData("paul100", "Paul", "paul@hotmail.com");
    }

    @Test
    void successSetsUsernameOnSelectRepositoryState() {
        presenter.prepareSuccessView(paul());

        assertEquals("paul100", selectRepositoryViewModel.getState().getUsername());
    }

    @Test
    void successSearchesOnceWithEmptyTerm() {
        presenter.prepareSuccessView(paul());

        assertEquals(1, searches.size());
        assertEquals("", searches.get(0).getSearchTerm());
    }

    @Test
    void successSwitchesToSelectRepositoryView() {
        presenter.prepareSuccessView(paul());

        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewName());
        assertTrue(events.contains("view changed: " + SelectRepositoryViewModel.SELECT_REPOSITORY));
    }

    @Test
    void successClearsLoginState() {
        LoginState loginState = loginViewModel.getState();
        loginState.setToken("paul_token_ssss");
        loginState.setLoginError("an earlier error");
        loginState.setStayLoggedIn(true);

        // expect that the loginstate is cleared once we leave it
        presenter.prepareSuccessView(paul());

        LoginState cleared = loginViewModel.getState();
        assertEquals("", cleared.getToken());
        assertNull(cleared.getLoginError());
        assertFalse(cleared.isStayLoggedIn());
        assertTrue(events.contains("login state"));
    }

    @Test
    void successPreparesUsernameThenSearchesThenSwitchesView() {
        presenter.prepareSuccessView(paul());

        // confirm that each call executed, and that it happened in the correct order
        assertEquals(List.of(
                "login state",
                "select repository state: paul100",
                "search: ''",
                "view changed: " + SelectRepositoryViewModel.SELECT_REPOSITORY
        ), events);
    }

    @Test
    void failShowsErrorAndStaysOnLoginView() {
        presenter.prepareFailView("No GitHub account found associated with token.");

        assertEquals("No GitHub account found associated with token.", loginViewModel.getState().getLoginError());
        assertEquals(List.of("login state"), events);
        assertTrue(searches.isEmpty());
        // confirm that the view is unchanged
        assertEquals("", viewManagerModel.getCurrentViewName());
        assertNull(selectRepositoryViewModel.getState().getUsername());
    }
}
