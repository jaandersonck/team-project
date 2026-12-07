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

    public SelectRepositoryState(SelectRepositoryState copy) {
        repositories = copy.repositories;
        repositoryError = copy.repositoryError;
        ownerUsername = copy.ownerUsername;
    }

    public SelectRepositoryState() {

    }

    /**
     * returns the repositories in the select repo view
     * @return the repositories
     */
    public List<String> getRepositories() {
        return repositories;
    }

    /**
     * sets the repositories into the select repo view
     * @param repositories the repositories
     */
    public void setRepositories(List<String> repositories) {
        this.repositories = repositories;
    }

    /**
     * returns the error message that is sent when the repository was not obtained
     * @return the error message
     */
    public String getRepositoryError() {
        return repositoryError;
    }

    /**
     * sets the error message when the repository was not obtained
     * @param repositoryError the error message
     */
    public void setRepositoryError(String repositoryError) {
        this.repositoryError = repositoryError;
    }

    /**
     * returns the username of the current user that is logged in
     * @return string of username
     */
    public String getUsername() {
        return ownerUsername;
    }

    /**
     * set the current logged in user
     * @param ownerUsername string of username
     */
    public void setUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

}
