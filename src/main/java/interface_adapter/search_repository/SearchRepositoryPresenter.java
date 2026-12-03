package interface_adapter.search_repository;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.select_repository.SelectRepositoryState;
import interface_adapter.select_repository.SelectRepositoryViewModel;

import use_case.search_repository.SearchRepositoryOutputBoundary;
import use_case.search_repository.SearchRepositoryOutputData;
import use_case.search_repository.SearchRepositoryResult;

/**
 * The Presenter for Search Repository UC
 */
public class SearchRepositoryPresenter
        implements SearchRepositoryOutputBoundary {

    private final SelectRepositoryViewModel viewModel;

    public SearchRepositoryPresenter(SelectRepositoryViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SearchRepositoryOutputData outputData) {

        final List<String> repositoryNames = new ArrayList<>();

        for (SearchRepositoryResult repo : outputData.getRepositories()) {
            repositoryNames.add(repo.getOwner() + "/" + repo.getName());
        }

        final SelectRepositoryState state = viewModel.getState();

        state.setRepositories(repositoryNames);
        state.setRepositoryError("");

        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        final SelectRepositoryState state = viewModel.getState();

        state.setRepositoryError(errorMessage);

        viewModel.notifyStateChanged();
    }
}
