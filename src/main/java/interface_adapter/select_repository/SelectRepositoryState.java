package interface_adapter.select_repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Includes information that the view model needs can also set and get the username
 */
public class SelectRepositoryState {

    private List<String> repositories = new ArrayList<>();
    private String repositoryError;
    private String ownerUsername;

    public SelectRepositoryState(SelectRepositoryState copy){
        repositories = copy.repositories;
        repositoryError = copy.repositoryError;
        ownerUsername = copy.ownerUsername;
    }

    public SelectRepositoryState(){

    }

    public List<String> getRepositories(){ return repositories; }

    public void setRepositories(List<String> repositories){ this.repositories = repositories; }

    public String getRepositoryError(){ return repositoryError; }

    public void setRepositoryError(String repositoryError){ this.repositoryError = repositoryError; }

    public String getUsername(){ return ownerUsername; }

    public void setUsername(String ownerUsername){ this.ownerUsername = ownerUsername;}

}
