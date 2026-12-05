package use_case.select_repository;

import data_access.InMemorySelectRepositoryDataAccessObject;
import entity.Repository;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SelectRepositoryInteractorTest {

    @Test
    void successTest() {
        Repository repo = new Repository( "cool-project", "paul100");

        // Kept as the concrete type so the test can check getCurrentRepository().
        InMemorySelectRepositoryDataAccessObject fakeDAO =
                new InMemorySelectRepositoryDataAccessObject(Map.of("paul100/cool-project", repo));

        SelectRepositoryInputData inputData =
                new SelectRepositoryInputData("paul100", "cool-project");

        SelectRepositoryOutputBoundary successPresenter = new SelectRepositoryOutputBoundary() {
            @Override
            public void prepareSuccessView(SelectRepositoryOutputData outputData) {
                assertEquals("paul100", outputData.getOwner());
                assertEquals("cool-project", outputData.getRepoName());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected.");
            }
        };

        SelectRepositoryInputBoundary interactor =
                new SelectRepositoryInteractor(fakeDAO, successPresenter);
        interactor.execute(inputData);

        // Confirm the selected repository is set as current in the DAO.
        assertEquals(repo, fakeDAO.getCurrentRepository());
    }

    @Test
    void failureRepositoryNotFoundTest() {
        Repository repo = new Repository( "cool-project", "paul100");

        // Kept as the concrete type so the test can check getCurrentRepository().
        InMemorySelectRepositoryDataAccessObject fakeDAO =
                new InMemorySelectRepositoryDataAccessObject(Map.of("cool-project", repo));

        SelectRepositoryInputData inputData =
                new SelectRepositoryInputData("paul100", "missing-repo");

        SelectRepositoryOutputBoundary failurePresenter = new SelectRepositoryOutputBoundary() {
            @Override
            public void prepareSuccessView(SelectRepositoryOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Repository:paul100/missing-repo not found", errorMessage);
            }
        };

        SelectRepositoryInputBoundary interactor =
                new SelectRepositoryInteractor(fakeDAO, failurePresenter);
        interactor.execute(inputData);

        // A failed selection must leave no current repository set.
        assertNull(fakeDAO.getCurrentRepository());
    }

    @Test
    void failureDataAccessExceptionTest() {
        SelectRepositoryDataAccessInterface throwingDAO = new SelectRepositoryDataAccessInterface() {
            @Override
            public Repository getRepository(String ownerUsername, String repoName)
                    throws DataAccessException {
                throw new DataAccessException("API timeout");
            }

            @Override
            public void setCurrentRepository(Repository repository) {
                fail("Should not set current repository when fetching fails.");
            }
        };

        SelectRepositoryInputData inputData =
                new SelectRepositoryInputData("paul100", "cool-project");

        SelectRepositoryOutputBoundary failurePresenter = new SelectRepositoryOutputBoundary() {
            @Override
            public void prepareSuccessView(SelectRepositoryOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Could not select repository paul100/cool-project: API timeout",
                        errorMessage);
            }
        };

        SelectRepositoryInputBoundary interactor =
                new SelectRepositoryInteractor(throwingDAO, failurePresenter);
        interactor.execute(inputData);
    }

    @Test
    void failedSelectionKeepsPreviouslySelectedRepository() {
        Repository current = new Repository("first", "alice");
        InMemorySelectRepositoryDataAccessObject repositories =
                new InMemorySelectRepositoryDataAccessObject(Map.of("alice/first", current));
        repositories.setCurrentRepository(current);
        List<String> errors = new ArrayList<>();
        SelectRepositoryOutputBoundary presenter = new SelectRepositoryOutputBoundary() {
            @Override
            public void prepareSuccessView(SelectRepositoryOutputData outputData) {
                fail("Selecting a missing repository should fail.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                errors.add(errorMessage);
            }
        };

        new SelectRepositoryInteractor(repositories, presenter)
                .execute(new SelectRepositoryInputData("alice", "missing"));

        assertEquals(List.of("Repository:alice/missing not found"), errors);
        assertSame(current, repositories.getCurrentRepository());
    }
}
