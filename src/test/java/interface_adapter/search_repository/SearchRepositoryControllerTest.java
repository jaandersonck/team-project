package interface_adapter.search_repository;

import org.junit.jupiter.api.Test;
import use_case.search_repository.SearchRepositoryInputBoundary;
import use_case.search_repository.SearchRepositoryInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SearchRepositoryControllerTest {
    @Test
    void testControllerPassesProperInput() {
        // fake input as if it came from the view
        String searchTerm = "jaandersonck/team-project";

        SearchRepositoryInputBoundary fakeInputBoundary = new SearchRepositoryInputBoundary() {
            @Override
            public void execute(SearchRepositoryInputData inputData) {
                // verify that the InputData was populated correctly
                assertEquals(searchTerm, inputData.getSearchTerm());
            }
        };

        SearchRepositoryController searchRepositoryController = new SearchRepositoryController(fakeInputBoundary);

        searchRepositoryController.execute(searchTerm);
    }
}
