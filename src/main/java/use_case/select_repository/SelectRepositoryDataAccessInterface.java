package use_case.select_repository;

import entity.Repository;
import use_case.DataAccessException;

import java.util.List;

/**
 * getter and setter methods that links interactor and the repository DAO
 */
public interface SelectRepositoryDataAccessInterface {

    Repository getRepository(String ownerUsername, String repoName)
            throws DataAccessException;// url is just the part after github.com


    void setCurrentRepository(Repository repository);


}
