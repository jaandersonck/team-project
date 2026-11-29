package use_case.logout;

import use_case.DataAccessException;
import use_case.login.LoginUserDataAccessInterface;
import use_case.select_repository.SelectRepositoryDataAccessInterface;

public class LogoutInteractor implements LogoutInputBoundary {
    private final LogoutOutputBoundary logoutPresenter;
    private final LogoutTokenDataAccessInterface tokenDataAccessObject;
    private final LogoutGithubDataAccessInterface userDataAccessObject;
    private final LogoutRepositoryDataAccessInterface repositoryDataAccessObject;

    public LogoutInteractor (LogoutOutputBoundary logoutPresenter,
                             LogoutTokenDataAccessInterface tokenDataAccessObject,
                             LogoutGithubDataAccessInterface userDataAccessObject,
                             LogoutRepositoryDataAccessInterface repositoryDataAccessObject){

        this.logoutPresenter = logoutPresenter;
        this.tokenDataAccessObject = tokenDataAccessObject;
        this.userDataAccessObject = userDataAccessObject;
        this.repositoryDataAccessObject = repositoryDataAccessObject;
    }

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
