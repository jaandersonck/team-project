package use_case.logout;

import use_case.DataAccessException;

public interface LogoutTokenDataAccessInterface {

    void clear() throws DataAccessException;
}
