package use_case.select_repository;

/**
 * link the prepareSuccessView and the prepareFailView methods that was called in the interactor to the presenter
 */
public interface SelectRepositoryOutputBoundary {

    void prepareSuccessView(SelectRepositoryOutputData selectRepositoryOutputData);

    void prepareFailView(String errorMessage);
}
