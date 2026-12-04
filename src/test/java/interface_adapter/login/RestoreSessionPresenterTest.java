package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.restore_session.RestoreSessionPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.restore_session.RestoreSessionOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RestoreSessionPresenterTest {

    private ViewManagerModel viewManagerModel;
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private LoginViewModel loginViewModel;
    // records the order things happen across the view models
    private List<String> events;
    private RestoreSessionPresenter presenter;

    @BeforeEach
    void setUp() {
        viewManagerModel = new ViewManagerModel();
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        loginViewModel = new LoginViewModel();
        events = new ArrayList<>();

        viewManagerModel.addListener(() ->
                events.add("view changed: " + viewManagerModel.getCurrentViewState()));
        selectRepositoryViewModel.addListener(() ->
                events.add("select repository state: " + selectRepositoryViewModel.getState().getUsername()));
        loginViewModel.addListener(() ->
                events.add("login state"));

        presenter = new RestoreSessionPresenter(
                viewManagerModel,
                selectRepositoryViewModel,
                loginViewModel
        );
    }

    private static RestoreSessionOutputData paul() {
        return new RestoreSessionOutputData("paul100", "Paul", "paul@hotmail.com");
    }

    @Test
    void successSetsUsernameOnSelectRepositoryState() {
        presenter.prepareSuccessView(paul());

        assertEquals("paul100", selectRepositoryViewModel.getState().getUsername());
    }

    @Test
    void successSwitchesToSelectRepositoryView() {
        presenter.prepareSuccessView(paul());

        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewState());
        assertTrue(events.contains("view changed: " + SelectRepositoryViewModel.SELECT_REPOSITORY));
    }

    @Test
    void successClearsLoginState() {
        LoginState loginState = loginViewModel.getState();
        loginState.setToken("paul_token_ssss");
        loginState.setLoginError("an earlier error");
        loginState.setStayLoggedIn(true);

        // expect that the login state is cleared once we leave it
        presenter.prepareSuccessView(paul());

        LoginState cleared = loginViewModel.getState();
        assertEquals("", cleared.getToken());
        assertNull(cleared.getLoginError());
    }

    @Test
    void successPreparesUsernameThenSwitchesViewInOrder() {
        presenter.prepareSuccessView(paul());

        // confirm that each call executed, and that it happened in the right order
        assertEquals(List.of(
                "login state",
                "select repository state: paul100",
                "view changed: " + SelectRepositoryViewModel.SELECT_REPOSITORY
        ), events);
    }

    @Test
    void failShowsErrorAndSwitchesToLoginView() {
        presenter.prepareFailView("No Github account found associated with token.");

        assertEquals("No Github account found associated with token.",
                loginViewModel.getState().getLoginError());
        assertEquals(List.of("login state", "view changed: " + LoginViewModel.VIEW_NAME), events);
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewState());
        assertNull(selectRepositoryViewModel.getState().getUsername());
    }

}
