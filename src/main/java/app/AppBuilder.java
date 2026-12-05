package app;

import data_access.*;
import entity.CommitTree;
import entity.Repository;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewState;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.pull_requests.PullRequestController;
import interface_adapter.pull_requests.PullRequestPresenter;
import interface_adapter.pull_requests.PullRequestsViewModel;
import interface_adapter.repo_date_filter.RepoDateFilterController;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;
import interface_adapter.repo_viewer.RepoVisualizerPresenter;
import interface_adapter.restore_session.RestoreSessionController;
import interface_adapter.restore_session.RestoreSessionPresenter;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.search_repository.SearchRepositoryPresenter;
import interface_adapter.select_repository.RepositorySelectedViewModel;
import interface_adapter.select_repository.SelectRepositoryController;
import interface_adapter.select_repository.SelectRepositoryPresenter;
import interface_adapter.select_repository.SelectRepositoryViewModel;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.pull_requests.PullRequestInteractor;
import use_case.repo_date_filter.RepoDateFilterInteractor;
import use_case.restore_session.RestoreSessionInteractor;
import use_case.search_repository.*;
import use_case.select_repository.SelectRepositoryInputBoundary;
import use_case.select_repository.SelectRepositoryInteractor;
import use_case.select_repository.SelectRepositoryOutputBoundary;
import view.LoginView;
import view.PullRequestsView;
import view.RepoDateFilterView;
import view.RepoView;
import view.SelectRepositoryView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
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
    private PullRequestsViewModel pullRequestsViewModel;
    private RestoreSessionController restoreSessionController;

    //Repository view
    private RepoView repositoryView;
    private SwingWorker<?, ?> historyWorker;
    private RepoViewModel repoViewModel;
    private RepoVisualizerOutputBoundary repoVisualizerOutputBoundary;
    //Repository view date filter
    private RepoDateFilterView repoDateFilterView;

    // The select-repository presenter publishes successful selections through this model.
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
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME.toString());
        return this;
    }

    /**
     * Creates the select repository view and adds it to the card panel.
     * @return this builder
     */
    public AppBuilder addSelectRepositoryView() {
        selectRepositoryViewModel = new SelectRepositoryViewModel();
        selectRepositoryView = new SelectRepositoryView(selectRepositoryViewModel);
        cardPanel.add(selectRepositoryView, SelectRepositoryViewModel.SELECT_REPOSITORY.toString());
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
    /**
     * Wires up the Repository View (repo view) use case 
     * @return this builder
     */
    public AppBuilder addRepositoryViewUseCase() {
        repoViewModel = new RepoViewModel();
        repositoryView = new RepoView(repoViewModel);
        repoVisualizerOutputBoundary = new RepoVisualizerPresenter(repoViewModel);
        cardPanel.add(repositoryView, RepoViewModel.VIEW_STATE.toString());
        repositoryView.onBranchSelected(this::loadBranchHistory);
        repositorySelectedViewModel.addListener(this::loadRepositoryBranches);
        return this;
    }

    private void loadRepositoryBranches() {
        final Repository selected = gitHubDataAccessObject.getCurrentRepository();
        repoDateFilterView.reset();
        repoDateFilterView.setVisible(false);
        repositoryView.setBranches(List.of(), null);
        repositoryView.showMessage("Loading branches…");

        final Callable<List<String>> fetchBranches =
                () -> gitHubDataAccessObject.getBranchesFromGithub(selected);
        loadInBackground(selected, fetchBranches, branches -> {
            if (branches.isEmpty()) {
                repositoryView.showMessage("This repository has no branches.");
                return;
            }

            String initial = selected.defaultBranch;
            if (branches.contains("main")) {
                initial = "main";
            }
            else if (!branches.contains(initial)) {
                initial = branches.get(0);
            }
            repositoryView.setBranches(branches, initial);
            loadBranchHistory(initial);
        });
    }

    private void loadBranchHistory(String branch) {
        final Repository selected = gitHubDataAccessObject.getCurrentRepository();
        repoDateFilterView.setVisible(false);
        repositoryView.showMessage("Loading commits for " + branch + "…");

        final Callable<CommitTree> fetchHistory =
                () -> gitHubDataAccessObject.fetchBranchHistory(selected, branch);
        loadInBackground(selected, fetchHistory, tree -> {
            selected.setViewingTree(tree);
            repoDateFilterView.applyRange();
            repoDateFilterView.setVisible(true);
        });
    }

    private <T> void loadInBackground(
            Repository repository,
            Callable<T> fetch,
            Consumer<T> display) {

        if (historyWorker != null) {
            historyWorker.cancel(true);
        }

        historyWorker = new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return fetch.call();
            }

            @Override
            protected void done() {
                final Repository currentRepository = gitHubDataAccessObject.getCurrentRepository();
                if (this != historyWorker || isCancelled() || repository != currentRepository) {
                    return;
                }

                try {
                    display.accept(get());
                }
                catch (ExecutionException exception) {
                    repositoryView.showMessage(
                            "Could not load history: " + exception.getCause().getMessage());
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    repositoryView.showMessage("Loading was interrupted.");
                }
            }
        };
        historyWorker.execute();
    }

    /** Appends the date filter after the repository view has been created. */
    public AppBuilder addRepositoryDateFilterUseCase() {
        final RepoDateFilterInteractor interactor =
                new RepoDateFilterInteractor(gitHubDataAccessObject, repoVisualizerOutputBoundary);
        final RepoDateFilterController controller = new RepoDateFilterController(interactor);

        repoDateFilterView = new RepoDateFilterView(repoViewModel, controller, repositoryView);
        return this;
    }

    /** Connects logout to the same session and repository stores used by login and selection. */
    public AppBuilder addLogoutUseCase() {
        final LogoutPresenter presenter = new LogoutPresenter(selectRepositoryViewModel, loginViewModel,
                viewManagerModel);
        final LogoutInteractor interactor = new LogoutInteractor(presenter, tokenDataAccessObject,
                gitHubDataAccessObject, gitHubDataAccessObject);
        selectRepositoryView.setLogoutController(new LogoutController(interactor));
        return this;
    }

    /** Prepares the controller that checks a saved session when the window is built. */
    public AppBuilder addRestoreSessionUseCase() {
        final RestoreSessionPresenter presenter = new RestoreSessionPresenter(viewManagerModel,
                selectRepositoryViewModel, loginViewModel);
        final RestoreSessionInteractor interactor = new RestoreSessionInteractor(gitHubDataAccessObject,
                tokenDataAccessObject, presenter);
        restoreSessionController = new RestoreSessionController(interactor);
        return this;
    }

    /** Registers the separate open pull requests screen. */
    public AppBuilder addPullRequestsView() {
        pullRequestsViewModel = new PullRequestsViewModel();
        final PullRequestsView pullRequestsView = new PullRequestsView(pullRequestsViewModel);
        final JButton back = new JButton("Back to repository");
        back.addActionListener(event -> {
            viewManagerModel.setState(RepoViewModel.VIEW_STATE);
            viewManagerModel.notifyViewChanged();
        });

        final JPanel repositoryCard = new JPanel(new BorderLayout());
        final JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEADING));
        navigation.add(back);
        repositoryCard.add(navigation, BorderLayout.NORTH);
        repositoryCard.add(pullRequestsView, BorderLayout.CENTER);
        cardPanel.add(repositoryCard, ViewState.OPEN_PULL_REQUESTS.toString());
        return this;
    }

    /** Connects the overview buttons to the picker and open pull requests. */
    public AppBuilder addPullRequestUseCase() {
        final PullRequestPresenter presenter = new PullRequestPresenter(pullRequestsViewModel);
        final PullRequestInteractor interactor = new PullRequestInteractor(gitHubDataAccessObject, presenter);
        final PullRequestController controller = new PullRequestController(interactor);

        final JButton back = new JButton("Back to repositories");
        back.addActionListener(event -> {
            viewManagerModel.setState(SelectRepositoryViewModel.SELECT_REPOSITORY);
            viewManagerModel.notifyViewChanged();
        });

        final JButton open = new JButton("View open PRs");
        open.addActionListener(event -> {
            final String repository = repositorySelectedViewModel.getState().getRepository();
            final String[] parts = repository.split("/", 2);
            controller.execute(parts[0], parts[1]);
            viewManagerModel.setState(ViewState.OPEN_PULL_REQUESTS);
            viewManagerModel.notifyViewChanged();
        });

        final JPanel actions = new JPanel();
        actions.add(back);
        actions.add(open);
        repositoryView.appendView(actions);
        return this;
    }

    /**
     * Builds the application window and restores a saved session when available.
     * @return the application frame
     */
    public JFrame build() {
        final JFrame application = new JFrame("User Login Example");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        initializeSession();
        return application;
    }

    private void initializeSession() {
        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        if (restoreSessionController != null && !tokenDataAccessObject.getToken().isBlank()) {
            restoreSessionController.execute();
        }
    }
}
