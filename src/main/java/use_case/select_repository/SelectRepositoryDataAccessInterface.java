package use_case.select_repository;

import entity.Repository;
import use_case.DataAccessException;

public interface SelectRepositoryDataAccessInterface {

    Repository getRepository(String repoName, String owner);// url is just the part after github.com


    void setCurrentRepository(Repository repository);

    // throw data access exception

}
