package use_case.restore_session;

import entity.User;
import use_case.DataAccessException;

/**
 * Interactor of the restore session UC
 */
public class RestoreSessionInteractor implements RestoreSessionInputBoundary {

    private final RestoreSessionGithubDataAccessInterface userDataAccess;
    private final RestoreSessionTokenDataAccessInterface tokenDataAccess;
    private final RestoreSessionOutputBoundary restoreSessionPresenter;

    /**
     * creates restore session interactor
     * @param userDataAccess retrieves and sets the token that was validated into the GithubDAO
     * @param tokenDataAccess retrieves the saved token from the JavaPrefsTokenDAO
     * @param restoreSessionPresenter passes the output data to the presenter when successful and passes
     *                                fail view if it fails
     */
    public RestoreSessionInteractor(RestoreSessionGithubDataAccessInterface userDataAccess,
                                    RestoreSessionTokenDataAccessInterface tokenDataAccess,
                                    RestoreSessionOutputBoundary restoreSessionPresenter) {
        this.userDataAccess = userDataAccess;
        this.tokenDataAccess = tokenDataAccess;
        this.restoreSessionPresenter = restoreSessionPresenter;

    }

    /**
     * First retrieves the token from the JavaPrefsTokenDAO
     * Then Validates the token, and once validated, it sets the token and the user
     * Prepares the success view
     * If not successful, it prepares the fail view
     */
    @Override
    public void execute() {
        // get the token saved

        String token = tokenDataAccess.getToken();

        // check if the token is valid, if it is get the user and set the token and the user
        try {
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
