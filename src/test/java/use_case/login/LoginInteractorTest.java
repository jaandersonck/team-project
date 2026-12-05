package use_case.login;
import data_access.InMemoryUserDataAccessObject;
import data_access.InMemoryTokenDataAccessObject;
import entity.UserFactory;
import entity.User;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoginInteractorTest {
    LoginOutputBoundary presenter;
    LoginViewModel loginViewModel;
    SelectRepositoryViewModel selectRepositoryViewModel;
    ViewManagerModel viewManagerModel;

    @BeforeEach
    void setup() {
        loginViewModel = new LoginViewModel();
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        viewManagerModel = new ViewManagerModel();
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        presenter = new LoginPresenter(viewManagerModel, selectRepositoryViewModel, loginViewModel);
    }

    @Test
    void successTest() {
        // Setup the conditions of a fake github api
        UserFactory factory = new UserFactory();
        User user = factory.create("paul100", "Paul", "paul@hotmail.com");

        // Kept as the concrete type so the test can read back the current token and user.
        InMemoryUserDataAccessObject fakeAPI = new InMemoryUserDataAccessObject(
                Map.of("paul_token_ssss", user));

        // Begin
        LoginTokenDataAccessInterface tokenStorage = new InMemoryTokenDataAccessObject();
        LoginInputData inputData = new LoginInputData("paul_token_ssss", false);

        LoginInputBoundary interactor = new LoginInteractor(fakeAPI, tokenStorage, presenter);
        interactor.execute(inputData);

        // the token and user are both current after a successful login
        assertEquals("paul_token_ssss", fakeAPI.getCurrentToken());
        assertEquals(user, fakeAPI.getCurrentUser());

        // the select repository view was prepared with the user and switched to
        assertEquals("paul100", selectRepositoryViewModel.getState().getUsername());
        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewState());
        assertNull(loginViewModel.getState().getLoginError());
    }

    @Test
    void failureUserDoesNotExistTest() {
        // Setup the conditions of a fake github api
        UserFactory factory = new UserFactory();
        User user = factory.create("paul100", "Paul", "paul@hotmail.com");

        // Kept as the concrete type so the test can read back the current token and user.
        InMemoryUserDataAccessObject fakeAPI = new InMemoryUserDataAccessObject(
                Map.of("paul_token_ssss", user));

        // Begin
        LoginTokenDataAccessInterface tokenStorage = new InMemoryTokenDataAccessObject();
        LoginInputData inputData = new LoginInputData("not a valid token", false);

        LoginInputBoundary interactor = new LoginInteractor(fakeAPI, tokenStorage, presenter);
        interactor.execute(inputData);

        // a failed login must leave no token or user behind
        assertNull(fakeAPI.getCurrentToken());
        assertNull(fakeAPI.getCurrentUser());

        // the error is shown on the login view, and we stay there
        assertEquals("No GitHub account found associated with token.", loginViewModel.getState().getLoginError());
        assertNull(selectRepositoryViewModel.getState().getUsername());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewState());
    }


    @Test
    void stayLoggedInSavesTokenTest() {
        // Setup the conditions of a fake github api
        UserFactory factory = new UserFactory();
        User user = factory.create("paul100", "Paul", "paul@hotmail.com");

        LoginUserDataAccessInterface fakeAPI = new InMemoryUserDataAccessObject(
                Map.of("paul_token_ssss", user));

        // Begin
        // Kept as the concrete type so the test can read back the saved token.
        InMemoryTokenDataAccessObject tokenStorage = new InMemoryTokenDataAccessObject();
        LoginInputData inputData = new LoginInputData("paul_token_ssss", true);

        // execute login with save session checked, we should be saving to the token store
        LoginInputBoundary interactor = new LoginInteractor(fakeAPI, tokenStorage, presenter);
        interactor.execute(inputData);

        assertEquals("paul_token_ssss", tokenStorage.getToken());
        assertEquals("paul100", selectRepositoryViewModel.getState().getUsername());
        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewState());
    }

    @Test
    void testNoSaveToken() {
        // Setup the conditions of a fake github api
        UserFactory factory = new UserFactory();
        User user = factory.create("paul100", "Paul", "paul@hotmail.com");

        LoginUserDataAccessInterface fakeAPI = new InMemoryUserDataAccessObject(
                Map.of("paul_token_ssss", user));

        // Begin
        // Kept as the concrete type so the test can read back the saved token.
        InMemoryTokenDataAccessObject tokenStorage = new InMemoryTokenDataAccessObject();
        LoginInputData inputData = new LoginInputData("paul_token_ssss", false);

        LoginInputBoundary interactor = new LoginInteractor(fakeAPI, tokenStorage, presenter);
        interactor.execute(inputData);

        assertEquals("", tokenStorage.getToken());
        assertEquals("paul100", selectRepositoryViewModel.getState().getUsername());
        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, viewManagerModel.getCurrentViewState());
    }

    @Test
    void failureDataAccessExceptionTest() {
        // A fake github api that can't be reached: every lookup throws.
        LoginUserDataAccessInterface brokenAPI = new LoginUserDataAccessInterface() {
            @Override
            public boolean tokenValid(String token) throws DataAccessException {
                throw new DataAccessException("GitHub is unreachable.");
            }

            @Override
            public User getUser(String token) throws DataAccessException {
                throw new DataAccessException("GitHub is unreachable.");
            }

            @Override
            public void setCurrentToken(String token) {
                fail("No token should be set when GitHub can't be reached.");
            }

            @Override
            public void setCurrentUser(User user) {
                fail("No user should be set when GitHub can't be reached.");
            }
        };

        // Begin
        // Kept as the concrete type so the test can read back the saved token.
        InMemoryTokenDataAccessObject tokenStorage = new InMemoryTokenDataAccessObject();
        LoginInputData inputData = new LoginInputData("paul_token_ssss", true);

        // the token the user typed into the login view
        LoginState loginState = loginViewModel.getState();
        loginState.setToken("paul_token_ssss");
        loginState.setStayLoggedIn(true);

        LoginInputBoundary interactor = new LoginInteractor(brokenAPI, tokenStorage, presenter);
        interactor.execute(inputData);

        // the token must not be saved, even though stay logged in was checked
        assertEquals("", tokenStorage.getToken());

        // the error is shown on the login view, what the user typed is kept, and we stay there
        assertEquals("Could not log in: GitHub is unreachable.", loginViewModel.getState().getLoginError());
        assertEquals("paul_token_ssss", loginViewModel.getState().getToken());
        assertTrue(loginViewModel.getState().isStayLoggedIn());
        assertNull(selectRepositoryViewModel.getState().getUsername());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewState());
    }
}
