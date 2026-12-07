package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import interface_adapter.select_repository.SelectRepositoryState;
import use_case.logout.LogoutOutputBoundary;

import java.util.ArrayList;

/**
 * Presenter for the Logout use case
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private final SelectRepositoryViewModel selectRepositoryViewModel;
    private final LoginViewModel loginViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * creates the logout presenter
     * @param selectRepositoryViewModel the view model for the repository selection view
     * @param loginViewModel the view model for the login vie
     * @param viewManagerModel switches the active view after logging out
     */
    public LogoutPresenter (SelectRepositoryViewModel selectRepositoryViewModel,
                            LoginViewModel loginViewModel,
                            ViewManagerModel viewManagerModel) {
        this.selectRepositoryViewModel = selectRepositoryViewModel;
        this.loginViewModel = loginViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Prepares the view after a successful logout by clearing repository and login state
     * and switching back to the login view.
     */
    @Override
    public void prepareSuccessView() {

        // we need to switch to the login view which has empty token
        // we also need to set the username in the Select repo State to be empty and clear the repositories

        // get the select repo state and clear all the username and list of repository
        SelectRepositoryState selectRepositoryState = selectRepositoryViewModel.getState();
        selectRepositoryState.setUsername("");
        selectRepositoryState.setRepositories(new ArrayList<>());
        selectRepositoryState.setRepositoryError(null);

        //notify change in state
        this.selectRepositoryViewModel.notifyStateChanged();

        // get login state and clear the token and the stay logged in
        LoginState loginState = loginViewModel.getState();
        loginState.setToken("");
        loginState.setLoginError(null);
        loginState.setStayLoggedIn(false);
        this.loginViewModel.notifyStateChanged();

        // notify the view manager model to switch to login view
        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();

    }

    /**
     * Prepares the failure view by storing the error message in the repository state
     * and notifying observers.
     * @param errorMessage errorMessage the explanation of the failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        SelectRepositoryState selectRepositoryState = selectRepositoryViewModel.getState();
        selectRepositoryState.setRepositoryError(errorMessage);
        this.selectRepositoryViewModel.notifyStateChanged();

        // TODO: also attach error messages to other view models that are work in progress when its ready

    }

}
