package interface_adapter.login;

import interface_adapter.select_repository.SelectRepositoryController;
import org.junit.jupiter.api.Test;
import use_case.select_repository.SelectRepositoryInputBoundary;
import use_case.select_repository.SelectRepositoryInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SelectRepositoryControllerTest {

    @Test
    void testControllerPassesProperInput() {
        // Fake input as if it came from the view (owner/repo format)
        String repositoryURL = "paul100/my-repo";

        SelectRepositoryInputBoundary fakeInputBoundary = new SelectRepositoryInputBoundary() {
            @Override
            public void execute(SelectRepositoryInputData selectRepositoryInputData) {
                assertEquals("paul100", selectRepositoryInputData.getOwner());
                assertEquals("my-repo", selectRepositoryInputData.getRepoName());
            }
        };

        SelectRepositoryController controller = new SelectRepositoryController(fakeInputBoundary);
        controller.execute(repositoryURL);

    }
}
