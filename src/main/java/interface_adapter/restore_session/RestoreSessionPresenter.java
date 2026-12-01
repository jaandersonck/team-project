package interface_adapter.restore_session;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.select_repository.SelectRepositoryState;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import use_case.restore_session.RestoreSessionOutputBoundary;
import use_case.restore_session.RestoreSessionOutputData;

/**
 * Presenter of the restore session UC
 */
public class RestoreSessionPresenter implements RestoreSessionOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final SelectRepositoryViewModel selectRepositoryViewModel;
    private final ViewManagerModel viewManagerModel;
    private final SearchRepositoryController searchRepositoryController;

    /**
     * Creates the restore session presenter.
     * @param viewManagerModel switches the active view after a successful restore session
     * @param selectRepositoryViewModel the view model of the view shown after a successful restore session
     * @param loginViewModel the login view's view model
     * @param searchRepositoryController runs the search repository use case to list the user's repositories
     */
    public RestoreSessionPresenter(ViewManagerModel viewManagerModel,
                          SelectRepositoryViewModel selectRepositoryViewModel,
                          LoginViewModel loginViewModel,
                          SearchRepositoryController searchRepositoryController) {
        this.viewManagerModel = viewManagerModel;
        this.selectRepositoryViewModel = selectRepositoryViewModel;
        this.loginViewModel = loginViewModel;
        this.searchRepositoryController = searchRepositoryController;
    }

    /**
     * Prepares the success view for the Restore Session Use Case: clears the login view's state, prepares the select
     * repository view with the user's username and repositories, and switches to it.
     * @param response the output data
     */
    @Override
    public void prepareSuccessView(RestoreSessionOutputData response) {
        // leaving this view behind, clear its state
        this.loginViewModel.setState(new LoginState());
        this.loginViewModel.notifyStateChanged();

        // prepare the select repository view with the logged-in user
        final SelectRepositoryState selectRepositoryState = selectRepositoryViewModel.getState();
        selectRepositoryState.setUsername(response.getUsername());
        this.selectRepositoryViewModel.notifyStateChanged();

        // an empty search term returns the user's own repositories, and sets them into the selectRepositoryState's
        // repository list.
        this.searchRepositoryController.execute("");

        // switch to the select repository view
        this.viewManagerModel.setState(SelectRepositoryViewModel.SELECT_REPOSITORY);
        this.viewManagerModel.notifyViewChanged();
    }

    /**
     * Prepares the fail view and set the Login view to the viewManager when it fails
     * @param error the explanation of the failure
     */
    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();

        // explicitly tell the viewManager to show the login screen
        this.viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();
    }

}
