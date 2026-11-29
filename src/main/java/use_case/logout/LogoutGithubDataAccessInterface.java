package use_case.logout;

import entity.Repository;
import entity.User;

public interface LogoutGithubDataAccessInterface {

    void setCurrentUser(User user);

    void setCurrentToken(String token);
}
