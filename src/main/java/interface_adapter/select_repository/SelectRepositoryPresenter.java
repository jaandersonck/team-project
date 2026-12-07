package interface_adapter.select_repository;

import interface_adapter.ViewManagerModel;
import use_case.select_repository.SelectRepositoryOutputBoundary;
import use_case.select_repository.SelectRepositoryOutputData;

/**
 * Presenter will change the output data to visualizable information and pass it into the view model
 */

public class SelectRepositoryPresenter implements SelectRepositoryOutputBoundary {

    private final SelectRepositoryViewModel selectRepositoryViewModel;
    private final RepositorySelectedViewModel repositorySelectedViewModel;
    private final ViewManagerModel viewManagerModel;

    public SelectRepositoryPresenter(SelectRepositoryViewModel selectRepositoryViewModel,
                                     RepositorySelectedViewModel repositorySelectedViewModel,
                                     ViewManagerModel viewManagerModel) {

        this.selectRepositoryViewModel = selectRepositoryViewModel;
        this.repositorySelectedViewModel = repositorySelectedViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Publishes the selected repository and opens its pull-request list.
     * @param response the Output Data Object that is passed from the interactor
     */
    @Override
    public void prepareSuccessView(SelectRepositoryOutputData response) {

        repositorySelectedViewModel.getState().setRepository(response.getOwner() + "/" + response.getRepoName());
        repositorySelectedViewModel.notifyStateChanged();

        // Keep the signed-in username when returning to the repository picker.
        final SelectRepositoryState nextState = new SelectRepositoryState();
        nextState.setUsername(selectRepositoryViewModel.getState().getUsername());
        this.selectRepositoryViewModel.setState(nextState);
        this.selectRepositoryViewModel.notifyStateChanged();

        this.viewManagerModel.setState(RepositorySelectedViewModel.VIEW_NAME);
        this.viewManagerModel.notifyViewChanged();

    }

    /**
     * will keep the select repository view and send the error message.
     * @param error the error message
     */
    @Override
    public void prepareFailView(String error) {

        final SelectRepositoryState selectRepositoryState = selectRepositoryViewModel.getState();
        selectRepositoryState.setRepositoryError(error);
        selectRepositoryViewModel.notifyStateChanged();

    }
}
