package use_case.logout;

import use_case.DataAccessException;
import use_case.login.LoginUserDataAccessInterface;
import use_case.select_repository.SelectRepositoryDataAccessInterface;

/**
 * Interactor for the logout UC
 */
public class LogoutInteractor implements LogoutInputBoundary {
    private final LogoutOutputBoundary logoutPresenter;
    private final LogoutTokenDataAccessInterface tokenDataAccessObject;
    private final LogoutGithubDataAccessInterface userDataAccessObject;
    private final LogoutRepositoryDataAccessInterface repositoryDataAccessObject;

    /**
     * creates the logout interactor
     * @param logoutPresenter the presenter that updates the view after logout
     * @param tokenDataAccessObject clears the saved authentication token
     * @param userDataAccessObject clears the in-memory token and current user
     * @param repositoryDataAccessObject clears the in-memory selected repository
     */
    public LogoutInteractor (LogoutOutputBoundary logoutPresenter,
                             LogoutTokenDataAccessInterface tokenDataAccessObject,
                             LogoutGithubDataAccessInterface userDataAccessObject,
                             LogoutRepositoryDataAccessInterface repositoryDataAccessObject){

        this.logoutPresenter = logoutPresenter;
        this.tokenDataAccessObject = tokenDataAccessObject;
        this.userDataAccessObject = userDataAccessObject;
        this.repositoryDataAccessObject = repositoryDataAccessObject;
    }

    /**
     * Executes the logout use case by clearing saved and in-memory session/repository data
     * and notifying the presenter of success or failure.
     */
    @Override
    public void execute(){
        try{
            // clears the saved token
            tokenDataAccessObject.clear();

            // clears the in memory token and the user
            if(userDataAccessObject != null){
                userDataAccessObject.setCurrentToken(null);
                userDataAccessObject.setCurrentUser(null);
            }
            // clears the memory of the repository
            if(repositoryDataAccessObject != null){
                repositoryDataAccessObject.setCurrentRepository(null);
            }

            logoutPresenter.prepareSuccessView();

        }catch (DataAccessException exception){
            logoutPresenter.prepareFailView(exception.getMessage());
        }

    }
}
