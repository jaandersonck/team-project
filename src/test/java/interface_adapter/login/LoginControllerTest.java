package interface_adapter.login;
import org.junit.jupiter.api.Test;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

import static org.junit.jupiter.api.Assertions.*;

public class LoginControllerTest {
    @Test
    void testControllerPassesProperInput() {
        // fake inputs as if they came from the view
        String token = "my token";
        boolean stayLoggedIn = true;

        LoginInputBoundary fakeInputBoundary = new LoginInputBoundary() {
            @Override
            public void execute(LoginInputData loginInputData) {
                assertEquals(token, loginInputData.getToken());
                assertEquals(stayLoggedIn, loginInputData.isStayLoggedIn());
            }
        };

        LoginController loginController = new LoginController(fakeInputBoundary);

        loginController.execute(token, stayLoggedIn);
    }
}
