package use_case.logout;

import entity.Repository;

public interface LogoutRepositoryDataAccessInterface {

    void setCurrentRepository(Repository repository);
}
