package use_case.select_repository;

/**
 * input data for select repository
 * repoName is repository name
 * owner is the owner's Username
 */

public class SelectRepositoryInputData {

    private final String ownerUsername;
    private final String repoName;

    public SelectRepositoryInputData( String ownerUsername, String repoName){

        this.ownerUsername = ownerUsername;
        this.repoName = repoName;
    }


    String getRepoName(){ return repoName; }

    String getOwner(){ return ownerUsername; }

}
