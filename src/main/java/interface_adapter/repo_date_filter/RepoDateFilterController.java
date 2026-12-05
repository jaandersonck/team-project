package interface_adapter.repo_date_filter;

import use_case.repo_date_filter.RepoDateFilterInputBoundary;

public class RepoDateFilterController {
    private RepoDateFilterInputBoundary interactor;
    public RepoDateFilterController(RepoDateFilterInputBoundary interactor) {
        this.interactor = interactor;
    }
    public void execute(String formerDate, String latterDate) {
        interactor.execute(formerDate, latterDate);
    }
}
