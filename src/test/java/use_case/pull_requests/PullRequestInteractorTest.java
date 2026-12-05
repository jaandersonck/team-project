package use_case.pull_requests;

import entity.PullRequest;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PullRequestInteractorTest {
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final PullRequestInputData repository = new PullRequestInputData("octocat", "team-project");

    @Test
    void returnsOldestFirstWithMetadataAndAge() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        PullRequest newest = new PullRequest();
        newest.setNumber(12);
        newest.setCreatedAt(today.minusDays(2));
        PullRequest oldest = new PullRequest();
        oldest.setNumber(4);
        oldest.setTitle("Add repository search");
        oldest.setUser("teammate");
        oldest.setBody("Adds repository search by name.");
        oldest.setCreatedAt(today.minusDays(9));
        oldest.setDraft(true);
        PullRequestInteractor interactor = new PullRequestInteractor((owner, name) -> {
            assertEquals("octocat", owner);
            assertEquals("team-project", name);
            return List.of(newest, oldest);
        }, presenter);

        interactor.execute(repository);

        assertNull(presenter.error);
        assertNotNull(presenter.results);
        assertEquals(2, presenter.results.size());
        PullRequestOutputData first = presenter.results.get(0);
        PullRequestOutputData second = presenter.results.get(1);
        assertEquals(4, first.getNumber());
        assertEquals("Add repository search", first.getTitle());
        assertEquals("teammate", first.getUser());
        assertEquals("Adds repository search by name.", first.getBody());
        assertTrue(first.isDraft());
        assertEquals(12, second.getNumber());
        assertFalse(second.isDraft());

        // Allow the UTC date to advance if the test runs across midnight.
        long latestAge = ChronoUnit.DAYS.between(oldest.getCreatedAt(), LocalDate.now(ZoneOffset.UTC));
        assertTrue(first.getAgeInDays() >= 9 && first.getAgeInDays() <= latestAge);
        assertEquals(first.getAgeInDays() - 7, second.getAgeInDays());
    }

    @Test
    void noOpenPullRequestsReturnsEmptySuccess() {
        PullRequestInteractor interactor = new PullRequestInteractor((owner, name) -> List.of(), presenter);

        interactor.execute(repository);

        assertEquals(List.of(), presenter.results);
        assertNull(presenter.error);
    }

    @Test
    void rejectsInvalidRepositoryWithoutCallingDataAccess() {
        PullRequestInteractor interactor = new PullRequestInteractor(
                (owner, name) -> fail("Invalid repository should not reach data access"), presenter);
        List<PullRequestInputData> invalidRepositories = List.of(
                new PullRequestInputData(null, "team-project"),
                new PullRequestInputData(" ", "team-project"),
                new PullRequestInputData("octocat", null),
                new PullRequestInputData("octocat", " "));

        for (PullRequestInputData invalidRepository : invalidRepositories) {
            assertInvalidRepository(interactor, invalidRepository);
        }
        assertInvalidRepository(interactor, null);
    }

    @Test
    void reportsDataAccessFailure() {
        PullRequestInteractor interactor = new PullRequestInteractor((owner, name) -> {
            throw new DataAccessException("GitHub unavailable");
        }, presenter);

        interactor.execute(repository);

        assertEquals("Could not retrieve pull requests: GitHub unavailable", presenter.error);
        assertNull(presenter.results);
    }

    private void assertInvalidRepository(PullRequestInteractor interactor, PullRequestInputData input) {
        presenter.error = null;
        interactor.execute(input);
        assertEquals("Invalid repository.", presenter.error);
        assertNull(presenter.results);
    }

    private static class RecordingPresenter implements PullRequestOutputBoundary {
        private List<PullRequestOutputData> results;
        private String error;

        @Override
        public void prepareSuccessView(List<PullRequestOutputData> outputData) {
            results = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
