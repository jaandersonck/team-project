package use_case.restore_session;

import java.util.Map;

import org.junit.jupiter.api.Test;

import data_access.InMemorySelectRepositoryDataAccessObject;
import data_access.InMemoryTokenDataAccessObject;
import data_access.InMemoryUserDataAccessObject;
import entity.User;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.restore_session.RestoreSessionPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import use_case.login.LoginInputData;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;

import static org.junit.jupiter.api.Assertions.*;

class SessionLifecycleTest {
    @Test
    void logoutPreventsRestoreOnNextLaunch() {
        String token = "alice-token";
        User alice = new User("alice", "Alice", null);
        Map<String, User> accounts = Map.of(token, alice);
        InMemoryTokenDataAccessObject savedTokens = new InMemoryTokenDataAccessObject();
        InMemoryUserDataAccessObject session = new InMemoryUserDataAccessObject(accounts);
        ViewManagerModel views = new ViewManagerModel();
        LoginViewModel login = new LoginViewModel();
        SelectRepositoryViewModel selection = new SelectRepositoryViewModel();

        LoginPresenter loginPresenter = new LoginPresenter(views, selection, login);
        new LoginInteractor(session, savedTokens, loginPresenter).execute(new LoginInputData(token, true));
        assertEquals(token, savedTokens.getToken());
        assertSame(alice, session.getCurrentUser());
        assertEquals(SelectRepositoryViewModel.SELECT_REPOSITORY, views.getCurrentViewState());

        LogoutPresenter logoutPresenter = new LogoutPresenter(selection, login, views);
        new LogoutInteractor(logoutPresenter, savedTokens, session,
                new InMemorySelectRepositoryDataAccessObject(Map.of())).execute();
        assertEquals("", savedTokens.getToken());
        assertEquals(LoginViewModel.VIEW_NAME, views.getCurrentViewState());

        // A fresh app sees the same accounts and token store, but has no in-memory session.
        InMemoryUserDataAccessObject newSession = new InMemoryUserDataAccessObject(accounts);
        ViewManagerModel newViews = new ViewManagerModel();
        LoginViewModel newLogin = new LoginViewModel();
        RestoreSessionPresenter restorePresenter =
                new RestoreSessionPresenter(newViews, new SelectRepositoryViewModel(), newLogin);
        new RestoreSessionInteractor(newSession, savedTokens, restorePresenter).execute();

        assertNull(newSession.getCurrentUser());
        assertNull(newSession.getCurrentToken());
        assertNotNull(newLogin.getState().getLoginError());
        assertEquals(LoginViewModel.VIEW_NAME, newViews.getCurrentViewState());
    }
}
