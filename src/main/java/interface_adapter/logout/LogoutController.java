package interface_adapter.logout;
import use_case.logout.LogoutInputBoundary;

/**
 * Controller for the logout use case
 */
public class LogoutController {

    private final LogoutInputBoundary logoutInteractor;

    /**
     * creates the logout controller
     * @param logoutInteractor used to call the execute method in the input boundary
     */
    public LogoutController(LogoutInputBoundary logoutInteractor) {
        this.logoutInteractor = logoutInteractor;
    }

    /**
     * calls the execute method in the input boundary
     */
    public void execute() {
        logoutInteractor.execute();
    }
}
