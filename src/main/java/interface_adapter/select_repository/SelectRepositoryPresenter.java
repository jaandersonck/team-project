package interface_adapter.select_repository;

import interface_adapter.select_repository.SelectRepositoryViewModel;
import use_case.select_repository.SelectRepositoryOutputBoundary;
import use_case.select_repository.SelectRepositoryOutputData;

/**
 * Presenter will change the output data to visualizable information and pass it into the view model
 * @ repositorySelectedViewModel is a placeholder for the Taha's view model
 */

public class SelectRepositoryPresenter implements SelectRepositoryOutputBoundary{

    private final SelectRepositoryViewModel selectRepositoryViewModel;
    private final RepositorySelectedViewModel repositorySelectedViewModel;

    public SelectRepositoryPresenter(SelectRepositoryViewModel selectRepositoryViewModel,
                                     RepositorySelectedViewModel repositorySelectedViewModel){

        this.selectRepositoryViewModel = selectRepositoryViewModel;
        this.repositorySelectedViewModel = repositorySelectedViewModel;
    }

    @Override
    public void prepareSuccessView(SelectRepositoryOutputData response){
        final RepositorySelectedState repositorySelectedState = repositorySelectedViewModel.getState();
        String repository = response.getOwner() + "/" + response.getRepoName();
        repositorySelectedState.setRepository(repository);
        this.repositorySelectedViewModel.notifyStateChanged();

        // clear the select repository view model
        this.selectRepositoryViewModel.setState(new SelectRepositoryState());
        this.selectRepositoryViewModel.notifyStateChanged();

        // if we have a view manager it will go under here

    }

    @Override
    public void prepareFailView(String error){

        final SelectRepositoryState selectRepositoryState = selectRepositoryViewModel.getState();
        selectRepositoryState.setRepositoryError(error);
        selectRepositoryViewModel.notifyStateChanged();

    }
}
