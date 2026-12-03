package use_case.logout;

import entity.Repository;

/**
 * DA interface that accesses the repository DAO
 */
public interface LogoutRepositoryDataAccessInterface {

    void setCurrentRepository(Repository repository);
}
