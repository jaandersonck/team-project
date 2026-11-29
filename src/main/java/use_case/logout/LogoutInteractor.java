package use_case.logout;

import use_case.DataAccessException;
import use_case.login.LoginUserDataAccessInterface;

public class LogoutInteractor implements LogoutInputBoundary {
    private final LogoutOutputBoundary logoutPresenter;
    private final LogoutTokenDataAccessInterface tokenDataAccessObject;
    private final LoginUserDataAccessInterface userDataAccessObject;

    public LogoutInteractor (LogoutOutputBoundary logoutPresenter,
                             LogoutTokenDataAccessInterface tokenDataAccessObject,
                             LoginUserDataAccessInterface userDataAccessObject){

        this.logoutPresenter = logoutPresenter;
        this.tokenDataAccessObject = tokenDataAccessObject;
        this.userDataAccessObject = userDataAccessObject;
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

            logoutPresenter.prepareSuccessView();

        }catch (DataAccessException exception){
            logoutPresenter.prepareFailView(exception.getMessage());
        }

    }
}
