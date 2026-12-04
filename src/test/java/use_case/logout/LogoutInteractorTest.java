package use_case.logout;

import data_access.InMemoryTokenDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import data_access.InMemorySelectRepositoryDataAccessObject;
import entity.Repository;
import entity.User;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import use_case.DataAccessException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class LogoutInteractorTest {

    private LogoutOutputBoundary presenter;
    private LoginViewModel loginViewModel;
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private ViewManagerModel viewManagerModel;

    @BeforeEach
    void setUp() {
        loginViewModel = new LoginViewModel();
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        viewManagerModel = new ViewManagerModel();
        presenter = new LogoutPresenter(selectRepositoryViewModel, loginViewModel, viewManagerModel);
    }

    @Test
    void successClearsSessionKeepsStoredDataAndUpdatesViews() {
        User user = new UserFactory().create("paul100", "Paul", "paul@hotmail.com");
        Repository repo = new Repository("team-project", "paul100");
        String token = "paul_token_ssss";

        InMemoryTokenDataAccessObject tokenDAO = new InMemoryTokenDataAccessObject(token);
        InMemoryUserDataAccessObject userDAO = new InMemoryUserDataAccessObject(Map.of(token, user));
        userDAO.setCurrentToken(token);
        userDAO.setCurrentUser(user);

        InMemorySelectRepositoryDataAccessObject repoDAO =
                new InMemorySelectRepositoryDataAccessObject(Map.of("paul100/team-project", repo));
        repoDAO.setCurrentRepository(repo);

        selectRepositoryViewModel.getState().setUsername("paul100");
        selectRepositoryViewModel.getState().setRepositories(List.of("paul100/team-project"));
        loginViewModel.getState().setToken(token);
        loginViewModel.getState().setStayLoggedIn(true);
        viewManagerModel.setState(SelectRepositoryViewModel.SELECT_REPOSITORY);

        LogoutInputBoundary interactor = new LogoutInteractor(presenter, tokenDAO, userDAO, repoDAO);
        interactor.execute();

        // Session data is cleared
        assertEquals("", tokenDAO.getToken());
        assertNull(userDAO.getCurrentToken());
        assertNull(userDAO.getCurrentUser());
        assertNull(repoDAO.getCurrentRepository());

        // Stored user and repo maps remain intact
        assertTrue(userDAO.tokenValid(token));
        assertSame(user, userDAO.getUser(token));

        // SelectRepositoryState, LoginState, and ViewManagerModel are updated
        assertEquals("", selectRepositoryViewModel.getState().getUsername());
        assertTrue(selectRepositoryViewModel.getState().getRepositories().isEmpty());
        assertNull(selectRepositoryViewModel.getState().getRepositoryError());
        assertEquals("", loginViewModel.getState().getToken());
        assertFalse(loginViewModel.getState().isStayLoggedIn());
        assertNull(loginViewModel.getState().getLoginError());
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewState());
    }

    @Test
    void failWhenTokenClearThrowsDataAccessExceptionUpdatesRepositoryError() {
        String errorMsg = "Could not clear token.";
        LogoutTokenDataAccessInterface failingTokenDAO = new LogoutTokenDataAccessInterface() {
            @Override
            public void clear() throws DataAccessException {
                throw new DataAccessException(errorMsg);
            }
        };

        InMemoryUserDataAccessObject userDAO = new InMemoryUserDataAccessObject(Map.of());
        InMemorySelectRepositoryDataAccessObject repoDAO =
                new InMemorySelectRepositoryDataAccessObject(Map.of());

        LogoutInputBoundary interactor =
                new LogoutInteractor(presenter, failingTokenDAO, userDAO, repoDAO);
        interactor.execute();

        assertEquals(errorMsg, selectRepositoryViewModel.getState().getRepositoryError());
    }

}
