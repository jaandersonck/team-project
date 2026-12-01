package use_case.restore_session;

/**
 * Output Boundary of the restore session UC
 */
public interface RestoreSessionOutputBoundary {

    /**
     * prepares the success view if the session is restored
     * @param restoreSessionOutputData data that is passed to the presenter
     */
    void prepareSuccessView(RestoreSessionOutputData restoreSessionOutputData);

    /**
     * prepares fail view if the session was not restored
     * @param error error message
     */
    void prepareFailView(String error);
}
