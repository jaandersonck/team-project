package use_case.restore_session;

public interface RestoreSessionOutputBoundary {

    void prepareSuccessView(RestoreSessionOutputData restoreSessionOutputData);

    void prepareFailView(String error);
}
