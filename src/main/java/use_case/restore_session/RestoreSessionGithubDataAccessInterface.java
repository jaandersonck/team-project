package use_case.restore_session;

import entity.User;
import use_case.DataAccessException;

public interface RestoreSessionGithubDataAccessInterface {

    boolean tokenValid(String token) throws DataAccessException;

    void setCurrentToken(String token);

    User getUser(String token) throws DataAccessException;

    void setCurrentUser(User user);
}
