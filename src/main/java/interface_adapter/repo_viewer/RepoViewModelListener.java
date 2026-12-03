package interface_adapter.repo_viewer;

public interface RepoViewModelListener {
    /**
     * Runs upon an update to the listened to view model
     */
    public void stateChanged();
}
