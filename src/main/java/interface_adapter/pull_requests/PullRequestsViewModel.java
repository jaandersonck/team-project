package interface_adapter.pull_requests;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for Pull Requests
 */
public class PullRequestsViewModel {

    private final List<PullRequestsViewModelListener> listeners =
            new ArrayList<>();

    public static final String VIEW_NAME = "pull requests";

    private PullRequestsState state = new PullRequestsState();

    public PullRequestsState getState() {
        return this.state;
    }

    public void setState(PullRequestsState state) {
        this.state = state;
    }

    public void addListener(PullRequestsViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (PullRequestsViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
