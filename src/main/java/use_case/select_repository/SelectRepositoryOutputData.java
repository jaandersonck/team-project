package use_case.select_repository;

/**
 * Output data of the select repository UC
 */
public class SelectRepositoryOutputData {

    private final String ownerUsername;
    private final String repoName;

    public SelectRepositoryOutputData (String ownerUsername, String repoName) {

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
