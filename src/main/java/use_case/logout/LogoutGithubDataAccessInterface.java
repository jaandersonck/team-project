package use_case.logout;

import entity.Repository;
import entity.User;

/**
 * The DA interface to access the Github DAO
 */
public interface LogoutGithubDataAccessInterface {

    void setCurrentUser(User user);

    void setCurrentToken(String token);
}
