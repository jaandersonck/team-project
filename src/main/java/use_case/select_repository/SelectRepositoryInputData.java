package use_case.select_repository;

/**
 * input data for select repository
 * repoName is repository name
 * owner is the owner's Username
 */

public class SelectRepositoryInputData {

    private final String ownerUsername;
    private final String repoName;

    public SelectRepositoryInputData( String ownerUsername, String repoName) {

        this.ownerUsername = ownerUsername;
        this.repoName = repoName;
    }


    /**
     * @return the repository name
     */
    public String getRepoName() {
        return repoName;
    }

    /**
     * @return the owner username
     */
    public String getOwner() {
        return ownerUsername;
    }

}
