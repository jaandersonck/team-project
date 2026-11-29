package app;

import data_access.*;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.search_repository.SearchRepositoryInputBoundary;
import use_case.search_repository.SearchRepositoryInputData;
import view.LoginView;
import view.SelectRepositoryView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.prefs.Preferences;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    final GitHubDataAccessObject userDataAccessObject = new GitHubDataAccessObject(new GitHubHTTPClient(), userFactory);
    final JavaPrefsTokenDataAccessObject tokenDataAccessObject = new JavaPrefsTokenDataAccessObject(
            Preferences.userRoot().node("JavaPrefsTokenDataAccessObjectTest")
    );

    private LoginViewModel loginViewModel;
    private LoginView loginView;

    // shared by the select repository and search repository use cases
    private final SelectRepositoryViewModel selectRepositoryViewModel = new SelectRepositoryViewModel();
    private SelectRepositoryView selectRepositoryView;

    // todo: placeholder
    // todo: this interactor does nothing.
    class FakeInteractor implements SearchRepositoryInputBoundary {
        public void execute(SearchRepositoryInputData inputData) {}
    }

    // todo: placeholder, using the above fake interactor, allow the login presenter to pretend to call the
    // todo: search repository use case. THIS NEEDS TO BE UPDATED ONCE THE SEARCHREPOSITORY USE CASE IS
    // todo: WIRED IN LIKE THE OTHERS BELOW.
    private final SearchRepositoryController searchRepositoryController =
            new SearchRepositoryController(new FakeInteractor());

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    /**
     * Creates the login view and its view model and adds it to the card panel.
     * @return this builder
     */
    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates the select repository view and adds it to the card panel.
     * @return this builder
     */
    public AppBuilder addSelectRepositoryView() {
        selectRepositoryView = new SelectRepositoryView(selectRepositoryViewModel);
        cardPanel.add(selectRepositoryView, SelectRepositoryViewModel.SELECT_REPOSITORY);
        return this;
    }

    /**
     * Wires up the login presenter, interactor and controller, and connects the controller to the login view.
     * Must be called after {@link #addLoginView()}.
     * @return this builder
     */
    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary = new LoginPresenter(viewManagerModel,
                selectRepositoryViewModel, loginViewModel, searchRepositoryController);
        final LoginInputBoundary loginInteractor = new LoginInteractor(
                userDataAccessObject, tokenDataAccessObject, loginOutputBoundary);

        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Builds the application window, starting on the login view.
     * @return the application frame
     */
    public JFrame build() {
        final JFrame application = new JFrame("User Login Example");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        // Set the starting view
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
