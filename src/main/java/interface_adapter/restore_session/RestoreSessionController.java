package interface_adapter.restore_session;

import use_case.restore_session.RestoreSessionInputBoundary;

public class RestoreSessionController {

    private final RestoreSessionInputBoundary restoreSessionInteractor;

    public RestoreSessionController(RestoreSessionInputBoundary restoreSessionInteractor){

        this.restoreSessionInteractor = restoreSessionInteractor;
    }

    public void execute(){

        restoreSessionInteractor.execute();
    }
}
