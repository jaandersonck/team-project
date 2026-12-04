package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class LogoutPresenterTest {

    private SelectRepositoryViewModel selectRepositoryViewModel;
    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private LogoutPresenter presenter;

    @BeforeEach
    void setUp() {
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        loginViewModel = new LoginViewModel();
        viewManagerModel = new ViewManagerModel();
        presenter = new LogoutPresenter(selectRepositoryViewModel, loginViewModel, viewManagerModel);
    }

    @Test
    void prepareSuccessViewClearsStatesAndSwitchesToLoginView() {
        selectRepositoryViewModel.getState().setUsername("paul100");
        selectRepositoryViewModel.getState().setRepositories(List.of("paul100/team-project"));
        selectRepositoryViewModel.getState().setRepositoryError("old error");

        loginViewModel.getState().setToken("paul_token_ssss");
        loginViewModel.getState().setLoginError("old login error");
        loginViewModel.getState().setStayLoggedIn(true);

        viewManagerModel.setState(SelectRepositoryViewModel.SELECT_REPOSITORY);

        AtomicBoolean repoNotified = new AtomicBoolean(false);
        AtomicBoolean loginNotified = new AtomicBoolean(false);
        AtomicBoolean viewNotified = new AtomicBoolean(false);

        selectRepositoryViewModel.addListener(() -> repoNotified.set(true));
        loginViewModel.addListener(() -> loginNotified.set(true));
        viewManagerModel.addListener(() -> viewNotified.set(true));

        presenter.prepareSuccessView();

        assertEquals("", selectRepositoryViewModel.getState().getUsername());
        assertTrue(selectRepositoryViewModel.getState().getRepositories().isEmpty());
        assertNull(selectRepositoryViewModel.getState().getRepositoryError());

        assertEquals("", loginViewModel.getState().getToken());
        assertNull(loginViewModel.getState().getLoginError());
        assertFalse(loginViewModel.getState().isStayLoggedIn());

        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getCurrentViewState());

        assertTrue(repoNotified.get());
        assertTrue(loginNotified.get());
        assertTrue(viewNotified.get());
    }

    @Test
    void prepareFailViewSetsRepositoryErrorAndNotifiesListener() {
        String errorMessage = "Could not clear token.";
        AtomicBoolean repoNotified = new AtomicBoolean(false);
        selectRepositoryViewModel.addListener(() -> repoNotified.set(true));

        presenter.prepareFailView(errorMessage);

        assertEquals(errorMessage, selectRepositoryViewModel.getState().getRepositoryError());
        assertTrue(repoNotified.get());
    }
}
