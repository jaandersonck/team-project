package interface_adapter.login;

import interface_adapter.ViewManagerModel;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.select_repository.SelectRepositoryState;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/**
 * The Presenter for the Login Use Case.
 */
public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel loginViewModel;
    private final SelectRepositoryViewModel selectRepositoryViewModel;
    private final ViewManagerModel viewManagerModel;
    private final SearchRepositoryController searchRepositoryController;

    /**
     * Creates the login presenter.
     * @param viewManagerModel switches the active view after a successful login
     * @param selectRepositoryViewModel the view model of the view shown after a successful login
     * @param loginViewModel the login view's view model
     * @param searchRepositoryController runs the search repository use case to list the user's repositories
     */
    public LoginPresenter(ViewManagerModel viewManagerModel,
                          SelectRepositoryViewModel selectRepositoryViewModel,
                          LoginViewModel loginViewModel,
                          SearchRepositoryController searchRepositoryController) {
        this.viewManagerModel = viewManagerModel;
        this.selectRepositoryViewModel = selectRepositoryViewModel;
        this.loginViewModel = loginViewModel;
        this.searchRepositoryController = searchRepositoryController;
    }

    /**
     * Prepares the success view for the Login Use Case: clears the login view's state, prepares the select
     * repository view with the user's username and repositories, and switches to it.
     * @param response the output data
     */
    @Override
    public void prepareSuccessView(LoginOutputData response) {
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
     * Prepares the failure view for the Login Use Case by showing the error on the login view.
     * @param error the explanation of the failure
     */
    @Override
    public void prepareFailView(String error) {
        final LoginState loginState = loginViewModel.getState();
        loginState.setLoginError(error);
        loginViewModel.notifyStateChanged();
    }
}
