package use_case.select_repository;

public interface SelectRepositoryOutputBoundary {

    void prepareSuccessView(SelectRepositoryOutputData selectRepositoryOutputData);

    void prepareFailView(String errorMessage);
}
