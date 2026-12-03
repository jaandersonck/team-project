package data_access;

import java.util.HashMap;
import java.util.Map;

import use_case.DataAccessException;
import entity.Repository;
import entity.User;
import use_case.logout.LogoutRepositoryDataAccessInterface;
import use_case.select_repository.SelectRepositoryDataAccessInterface;

/**
 * In memory Select Repository DAO that tests Select repository UC
 */

public class InMemorySelectRepositoryDataAccessObject implements SelectRepositoryDataAccessInterface,
        LogoutRepositoryDataAccessInterface {

    private final Map<String, Repository> repositoryByURL;

    private Repository currentRepository;
    private boolean shouldFail;

    /**
     * creates the Repository DAO
     * @param repositoryByURL Map that maps the string of url to the repository object
     */
    public InMemorySelectRepositoryDataAccessObject(Map<String, Repository> repositoryByURL){

        this.repositoryByURL = new HashMap<>(repositoryByURL);
        this.currentRepository = null;
        this.shouldFail = false;

    }

    /**
     * returns the repository object obtained from the github api
     * @param ownerUsername the username of the repository owner
     * @param repoName the name of the repository
     * @return the repository
     * @throws DataAccessException if the github API fails to get the repository this exception is activated
     */
    @Override
    public Repository getRepository( String ownerUsername, String repoName) throws DataAccessException {
        if (shouldFail){
            throw new DataAccessException("Simulated Github API failure");
        }
        final String url = ownerUsername + "/" + repoName;
        return repositoryByURL.get(url);
    }

    /**
     * sets the current selected repository
     * @param repository is the repository
     */
    @Override
    public void setCurrentRepository(Repository repository){
        this.currentRepository = repository;
    }

    public Repository getCurrentRepository(){
        return currentRepository;
    }

    public void setShouldFail(boolean shouldFail){
        this.shouldFail = shouldFail;
    }

}
