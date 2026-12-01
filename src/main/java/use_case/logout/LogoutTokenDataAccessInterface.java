package use_case.logout;

import use_case.DataAccessException;

/**
 * DA interface to access the token DAO
 */
public interface LogoutTokenDataAccessInterface {

    void clear() throws DataAccessException;
}
