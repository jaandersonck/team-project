package interface_adapter.login;
import interface_adapter.ViewManagerModel;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

import static org.junit.jupiter.api.Assertions.*;

public class LoginPresenterTest {
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private LoginOutputBoundary loginPresenter;

    @BeforeEach
    void setUp() {
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        loginViewModel = new LoginViewModel();
        viewManagerModel = new ViewManagerModel();
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        loginPresenter = new LoginPresenter(viewManagerModel, selectRepositoryViewModel, loginViewModel);
    }

    @Test
    void testSuccessView() {
        LoginOutputData loginOutputData = new LoginOutputData("paul", "Paul Lastname", "paul@example.com");

        // fake login state that got us to this point
        LoginState oldLoginState = loginViewModel.getState();
        oldLoginState.setToken("ghp_secret");
        oldLoginState.setLoginError("previous error");
        oldLoginState.setStayLoggedIn(true);

        // suppose the interactor ran with success:
        loginPresenter.prepareSuccessView(loginOutputData);

        // check that we cleared the loginstate
        LoginState newLoginState = loginViewModel.getState();
        assertNotSame(oldLoginState, newLoginState);
        assertEquals("", newLoginState.getToken());
        assertNull(newLoginState.getLoginError());
        assertFalse(newLoginState.isStayLoggedIn());

        // check that we updated selectRepositoryViewModel state properly
        assertEquals("paul", selectRepositoryViewModel.getState().getUsername());

        // check that the presenter switched the current view
        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewState());
    }

    @Test
    void testFailView() {
        // fake login state the user submitted
        LoginState oldLoginState = loginViewModel.getState();
        oldLoginState.setToken("ghp_badtoken");
        oldLoginState.setStayLoggedIn(true);

        // suppose the interactor ran and failed:
        loginPresenter.prepareFailView("Invalid token.");

        // check that the login state was kept, with the error added
        LoginState newLoginState = loginViewModel.getState();
        assertSame(oldLoginState, newLoginState);
        assertEquals("ghp_badtoken", newLoginState.getToken());
        assertTrue(newLoginState.isStayLoggedIn());
        assertEquals("Invalid token.", newLoginState.getLoginError());

        // check that the select repository state was not touched
        assertNull(selectRepositoryViewModel.getState().getUsername());

        // check that the presenter did not switch the current view
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewState());
    }

}
