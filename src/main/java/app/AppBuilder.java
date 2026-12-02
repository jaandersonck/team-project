package app;

import data_access.*;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.search_repository.SearchRepositoryPresenter;
import interface_adapter.select_repository.RepositorySelectedViewModel;
import interface_adapter.select_repository.SelectRepositoryController;
import interface_adapter.select_repository.SelectRepositoryPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.search_repository.*;
import use_case.select_repository.SelectRepositoryInputBoundary;
import use_case.select_repository.SelectRepositoryInteractor;
import use_case.select_repository.SelectRepositoryOutputBoundary;
import view.LoginView;
import view.SelectRepositoryView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    final GitHubDataAccessObject gitHubDataAccessObject = new GitHubDataAccessObject(new GitHubHTTPClient(), userFactory);
    final JavaPrefsTokenDataAccessObject tokenDataAccessObject = new JavaPrefsTokenDataAccessObject(
            Preferences.userRoot().node("JavaPrefsTokenDataAccessObjectTest")
    );

    private LoginViewModel loginViewModel;
    private LoginView loginView;

    // shared by the select repository and search repository use cases
    private SelectRepositoryViewModel selectRepositoryViewModel;
    private SelectRepositoryView selectRepositoryView;
    // todo: add pullrequest view and viewmodel here

    // TODO: PLACEHOLDER TO BE REPLACEDBY THE COMMIT TREE VIEW MODEL ONCE WE KNOW WHAT THIS NEEDS
    private final RepositorySelectedViewModel repositorySelectedViewModel = new RepositorySelectedViewModel();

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
        selectRepositoryViewModel = new SelectRepositoryViewModel();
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
                selectRepositoryViewModel, loginViewModel);
        final LoginInputBoundary loginInteractor = new LoginInteractor(
                gitHubDataAccessObject, tokenDataAccessObject, loginOutputBoundary);

        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Wires up the Select Repository Use case with its presenter, interactor, and controller.
     * @return this builder
     */
    public AppBuilder addSelectRepositoryUseCase() {
        final SelectRepositoryOutputBoundary selectRepositoryOutputBoundary = new SelectRepositoryPresenter(
                selectRepositoryViewModel, repositorySelectedViewModel, viewManagerModel
        );
        final SelectRepositoryInputBoundary selectRepositoryInputBoundary = new SelectRepositoryInteractor(
                gitHubDataAccessObject, selectRepositoryOutputBoundary);

        SelectRepositoryController selectRepositoryController = new SelectRepositoryController(selectRepositoryInputBoundary);

        selectRepositoryView.setSelectRepositoryController(selectRepositoryController);
        return this;
    }

    /**
     * Wires up Search Repository use case with its presenter, interactor, and controller.
     * @return this builder
     */
    public AppBuilder addSearchRepositoryUseCase() {
        final SearchRepositoryOutputBoundary searchRepositoryOutputBoundary = new SearchRepositoryPresenter(selectRepositoryViewModel);
        final SearchRepositoryInputBoundary searchRepositoryInputBoundary = new SearchRepositoryInteractor(
                gitHubDataAccessObject, searchRepositoryOutputBoundary);

        SearchRepositoryController searchRepositoryController = new SearchRepositoryController(searchRepositoryInputBoundary);

        selectRepositoryView.setSearchRepositoryController(searchRepositoryController);
        return this;
    }

    // todo: add logout, restore session use case
    // todo: add pullrequest view, use case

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
