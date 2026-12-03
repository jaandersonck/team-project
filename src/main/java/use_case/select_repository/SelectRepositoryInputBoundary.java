package use_case.select_repository;

/**
 * the boundary will link the execute() call from the controller to the interactor
 */
public interface SelectRepositoryInputBoundary {

    void execute(SelectRepositoryInputData selectRepositoryInputData);
}
