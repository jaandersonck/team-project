package use_case.logout;

/**
 * Output boundary for the logout UC
 */
public interface LogoutOutputBoundary {

    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
