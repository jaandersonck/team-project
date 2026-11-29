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

    public InMemorySelectRepositoryDataAccessObject(Map<String, Repository> repositoryByURL){

        this.repositoryByURL = new HashMap<>(repositoryByURL);
        this.currentRepository = null;
        this.shouldFail = false;

    }

    @Override
    public Repository getRepository( String ownerUsername, String repoName) throws DataAccessException {
        if (shouldFail){
            throw new DataAccessException("Simulated Github API failure");
        }
        final String url = ownerUsername + "/" + repoName;
        return repositoryByURL.get(url);
    }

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
