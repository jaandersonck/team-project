package use_case.pull_requests;

import entity.PullRequest;
import use_case.DataAccessException;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Interactor for Pull Request UC
 */
public class PullRequestInteractor implements PullRequestInputBoundary {

    private final PullRequestDataAccessInterface dataAccessObject;
    private final PullRequestOutputBoundary presenter;

    public PullRequestInteractor(
            PullRequestDataAccessInterface dataAccessObject,
            PullRequestOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(PullRequestInputData inputData) {

        if (inputData == null
                || inputData.getOwner() == null
                || inputData.getRepoName() == null
                || inputData.getOwner().isBlank()
                || inputData.getRepoName().isBlank()) {

            presenter.prepareFailView("Invalid repository.");
            return;
        }

        final String owner = inputData.getOwner();
        final String repoName = inputData.getRepoName();

        try {
            final List<PullRequest> pullRequests =
                    new ArrayList<>(dataAccessObject.getOpenPullRequests(owner, repoName));

            // Sort pull requests from oldest to newest
            pullRequests.sort(
                    Comparator.comparing(PullRequest::getCreatedAt));

            final List<PullRequestOutputData> outputData = new ArrayList<>();

            final LocalDate today = LocalDate.now(ZoneOffset.UTC);

            for (PullRequest pr : pullRequests) {

                final long ageInDays = ChronoUnit.DAYS.between(pr.getCreatedAt(), today);

                outputData.add(new PullRequestOutputData(
                        pr.getTitle(),
                        pr.getNumber(),
                        pr.getUser(),
                        pr.getBody(),
                        ageInDays,
                        pr.isDraft()
                ));
            }

            presenter.prepareSuccessView(outputData);
        }
        catch (DataAccessException exception) {
            presenter.prepareFailView("Could not retrieve pull requests: " + exception.getMessage());
        }
    }
}
