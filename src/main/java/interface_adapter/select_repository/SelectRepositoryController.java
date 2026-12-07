package interface_adapter.select_repository;

import use_case.select_repository.SelectRepositoryInputBoundary;
import use_case.select_repository.SelectRepositoryInputData;

/**
 * The controller of the select repository use case
 */
public class SelectRepositoryController {

    private final SelectRepositoryInputBoundary selectRepositoryInteractor;

    /**
     * creates the select repository controller
     * @param selectRepositoryInteractor object used to trigger the execute method
     */
    public SelectRepositoryController(SelectRepositoryInputBoundary selectRepositoryInteractor) {

        this.selectRepositoryInteractor = selectRepositoryInteractor;

    }

    /**
     * Executes the Select Repository Use Case
     * @param repositoryURL is the URL of the repository after github.com
     */

    public void execute(String repositoryURL) {
        String [] parts = repositoryURL.split("/");
        String ownerUsername = parts[0];
        String repoName = parts[1];

        final SelectRepositoryInputData selectRepositoryInputData =
                new SelectRepositoryInputData(ownerUsername, repoName);
        selectRepositoryInteractor.execute(selectRepositoryInputData);
    }

}
