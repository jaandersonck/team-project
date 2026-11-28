package use_case.select_repository;


public class SelectRepositoryOutputData {

    private final String ownerUsername;
    private final String repoName;

    public SelectRepositoryOutputData (String ownerUsername, String repoName){

        this.ownerUsername = ownerUsername;
        this.repoName = repoName;

    }

    public String getRepoName(){ return repoName; }

    public String getOwner(){ return ownerUsername; }

}
