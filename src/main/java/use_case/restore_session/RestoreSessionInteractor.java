package use_case.restore_session;

import entity.User;
import use_case.DataAccessException;

public class RestoreSessionInteractor implements RestoreSessionInputBoundary{

    private final RestoreSessionGithubDataAccessInterface userDataAccess;
    private final RestoreSessionTokenDataAccessInterface tokenDataAccess;
    private final RestoreSessionOutputBoundary restoreSessionPresenter;

    public RestoreSessionInteractor(RestoreSessionGithubDataAccessInterface userDataAccess,
                                    RestoreSessionTokenDataAccessInterface tokenDataAccess,
                                    RestoreSessionOutputBoundary restoreSessionPresenter){
        this.userDataAccess = userDataAccess;
        this.tokenDataAccess = tokenDataAccess;
        this.restoreSessionPresenter = restoreSessionPresenter;

    }

    @Override
    public void execute(){
        // get the token saved

        String token = tokenDataAccess.getToken();

        // check if the token is valid, if it is get the user and set the token and the user
        try{
            if (!userDataAccess.tokenValid(token)) {
                restoreSessionPresenter.prepareFailView("No Github account found associated with token.");
                return;
            }
            final User user = userDataAccess.getUser(token);

            userDataAccess.setCurrentToken(token);
            userDataAccess.setCurrentUser(user);

            // prepare the success view
            restoreSessionPresenter.prepareSuccessView(new RestoreSessionOutputData(
                    user.getUsername(), user.getName(), user.getEmail()));

        } catch (DataAccessException exception) {
            restoreSessionPresenter.prepareFailView("The session was not restored: " + exception.getMessage());
        }
    }
}
