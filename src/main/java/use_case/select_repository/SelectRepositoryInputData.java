package use_case.select_repository;

/**
 * input data for select repository
 */

public class SelectRepositoryInputData {

    private final String repoName;
    private final String owner;

    public SelectRepositoryInputData(String repoName, String owner){

        this.repoName = repoName;
        this.owner = owner;
    }


    String getRepoName(){ return repoName; }

    String getOwner(){ return owner; }

}
