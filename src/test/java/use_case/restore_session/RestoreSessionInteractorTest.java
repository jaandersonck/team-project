package use_case.restore_session;

import data_access.InMemoryUserDataAccessObject;
import data_access.InMemoryTokenDataAccessObject;
import entity.UserFactory;
import entity.User;
import org.junit.jupiter.api.Test;

import use_case.DataAccessException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RestoreSessionInteractorTest {

    @Test
    void successTest() {
        // Setup the conditions of a fake github api
        UserFactory factory = new UserFactory();
        User user = factory.create("paul100", "Paul", "paul@hotmail.com");

        RestoreSessionGithubDataAccessInterface fakeAPI = new InMemoryUserDataAccessObject(
                Map.of("paul_token_ssss", user));

        // Begin
        RestoreSessionTokenDataAccessInterface tokenStorage =
                new InMemoryTokenDataAccessObject("paul_token_ssss");

        // This creates a successPresenter that tests whether the test case is as we expect.
        RestoreSessionOutputBoundary successPresenter = new RestoreSessionOutputBoundary() {
            @Override
            public void prepareSuccessView(RestoreSessionOutputData user) {
                assertEquals("paul100", user.getUsername());
                assertEquals("Paul", user.getName());
                assertEquals("paul@hotmail.com", user.getEmail());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        RestoreSessionInputBoundary interactor = new RestoreSessionInteractor(fakeAPI, tokenStorage,
                successPresenter);
        interactor.execute();
    }

    @Test
    void failureInvalidTokenTest() {
        // Setup the conditions of a fake github api
        UserFactory factory = new UserFactory();
        User user = factory.create("paul100", "Paul", "paul@hotmail.com");

        RestoreSessionGithubDataAccessInterface fakeAPI = new InMemoryUserDataAccessObject(
                Map.of("paul_token_ssss", user));

        // Begin
        RestoreSessionTokenDataAccessInterface tokenStorage =
                new InMemoryTokenDataAccessObject("not a valid token");

        // This creates a presenter that tests whether the test case is as we expect.
        RestoreSessionOutputBoundary failurePresenter = new RestoreSessionOutputBoundary() {
            @Override
            public void prepareSuccessView(RestoreSessionOutputData user) {
                // this should never be reached since the test case should fail
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                // reaching the fail view is the expected outcome
            }
        };

        RestoreSessionInputBoundary interactor = new RestoreSessionInteractor(fakeAPI, tokenStorage,
                failurePresenter);
        interactor.execute();
    }

    @Test
    void noTokenTest() {
        // Setup the conditions of a fake github api
        UserFactory factory = new UserFactory();
        User user = factory.create("paul100", "Paul", "paul@hotmail.com");

        RestoreSessionGithubDataAccessInterface fakeAPI = new InMemoryUserDataAccessObject(
                Map.of("paul_token_ssss", user));

        // Begin
        // No saved token: the fake token storage defaults to the empty string.
        RestoreSessionTokenDataAccessInterface tokenStorage = new InMemoryTokenDataAccessObject();

        // This creates a presenter that tests whether the test case is as we expect.
        RestoreSessionOutputBoundary noTokenPresenter = new RestoreSessionOutputBoundary() {
            @Override
            public void prepareSuccessView(RestoreSessionOutputData user) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                // reaching the fail view is the expected outcome
            }
        };

        RestoreSessionInputBoundary interactor = new RestoreSessionInteractor(fakeAPI, tokenStorage,
                noTokenPresenter);
        interactor.execute();
    }

    @Test
    void userLookupFailureDoesNotPartiallyRestoreSession() {
        String savedToken = "saved-token";
        RestoreSessionGithubDataAccessInterface api = new RestoreSessionGithubDataAccessInterface() {
            @Override
            public boolean tokenValid(String token) {
                return savedToken.equals(token);
            }

            @Override
            public User getUser(String token) throws DataAccessException {
                assertEquals(savedToken, token);
                throw new DataAccessException("API timeout");
            }

            @Override
            public void setCurrentToken(String token) {
                fail("A failed restore must leave the current token untouched.");
            }

            @Override
            public void setCurrentUser(User user) {
                fail("A failed restore must leave the current user untouched.");
            }
        };
        List<String> errors = new ArrayList<>();
        RestoreSessionOutputBoundary presenter = new RestoreSessionOutputBoundary() {
            @Override
            public void prepareSuccessView(RestoreSessionOutputData outputData) {
                fail("Restoring a session without a user should fail.");
            }

            @Override
            public void prepareFailView(String error) {
                errors.add(error);
            }
        };

        new RestoreSessionInteractor(api, new InMemoryTokenDataAccessObject(savedToken), presenter)
                .execute();

        assertEquals(List.of("The session was not restored: API timeout"), errors);
    }
}
