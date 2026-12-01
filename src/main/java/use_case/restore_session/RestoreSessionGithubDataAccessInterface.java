package use_case.restore_session;

import entity.User;
import use_case.DataAccessException;

/**
 * DA interface that accesses the Github DAO
 */
public interface RestoreSessionGithubDataAccessInterface {

    /**
     * checks if the token retrieved is valid token
     * @param token the token
     * @return true if the token is valid, false if its not
     * @throws DataAccessException the exception class when the token is not valid
     */
    boolean tokenValid(String token) throws DataAccessException;

    /**
     * set the token in the DAO
     * @param token the token
     */
    void setCurrentToken(String token);

    /**
     * returns the user of the token
     * @param token the token
     * @return the user
     * @throws DataAccessException the exception class when the user does not exist
     */
    User getUser(String token) throws DataAccessException;

    /**
     * sets the current user
     * @param user the user
     */
    void setCurrentUser(User user);
}
