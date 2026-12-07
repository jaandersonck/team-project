package interface_adapter.restore_session;

import use_case.restore_session.RestoreSessionInputBoundary;

/**
 * controller of the restore session
 */

public class RestoreSessionController {

    private final RestoreSessionInputBoundary restoreSessionInteractor;

    /**
     * creates the restore session controller
     * @param restoreSessionInteractor used to call the execute method in the input boundary
     */
    public RestoreSessionController(RestoreSessionInputBoundary restoreSessionInteractor) {

        this.restoreSessionInteractor = restoreSessionInteractor;
    }

    /**
     * call the execute method in the input boundary
     */
    public void execute() {

        restoreSessionInteractor.execute();
    }
}
