package use_case.select_repository;

import entity.Repository;
import use_case.DataAccessException;

/**
 * Set the repository that the user has selected: checks the repository, makes it, and makes the repository current.
 */
public class SelectRepositoryInteractor implements SelectRepositoryInputBoundary {

    private final SelectRepositoryDataAccessInterface repositoryDataAccessObject;
    private final SelectRepositoryOutputBoundary selectRepositoryPresenter;

    /**
     * creates the select repository interactor.
     * @param repositoryDataAccessObject looks up repository by owner username and repository name
     * @param selectRepositoryPresenter the presenter told whether the repository is set or not
     */
    public SelectRepositoryInteractor(SelectRepositoryDataAccessInterface repositoryDataAccessObject,
                                      SelectRepositoryOutputBoundary selectRepositoryPresenter ) {

        this.repositoryDataAccessObject = repositoryDataAccessObject;
        this.selectRepositoryPresenter = selectRepositoryPresenter;

    }

    /**
     * executes the select repo use case.
     * gets the repository that the user selected, and checks if it exists
     * sets the repository in the DAO so it will know which repository the user is currently viewing
     * @param selectRepositoryInputData input data passed from the controller
     */
    @Override
    public void execute(SelectRepositoryInputData selectRepositoryInputData) {

        final String ownerUsername = selectRepositoryInputData.getOwner();
        final String repoName = selectRepositoryInputData.getRepoName();

        try {
            // get the repository that the user selected
            final Repository repository = repositoryDataAccessObject.getRepository(ownerUsername, repoName);
            // if the DAO returns null send a message
            if (repository == null) {
                selectRepositoryPresenter.prepareFailView(
                        "Repository:" + ownerUsername + "/" + repoName + " not found");
                return;
            }
            // set the current accessing repository to the DAO
            repositoryDataAccessObject.setCurrentRepository(repository);

            // create the output data with the repository name and owner name of the repository that the user selected
            selectRepositoryPresenter.prepareSuccessView(
                    new SelectRepositoryOutputData(repository.getOwner(), repository.getName()));

        }
        // if the DAO crashes, then send a message
        catch (DataAccessException exception) {
            selectRepositoryPresenter.prepareFailView(
                    "Could not select repository " + ownerUsername + "/" + repoName + ": " +
                            exception.getMessage());
        }
    }
}
