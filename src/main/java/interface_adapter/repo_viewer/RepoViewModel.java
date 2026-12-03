package interface_adapter.repo_viewer;

public class RepoViewModel {
    private RepoViewState state;
    public void setState(RepoViewState state) {
        this.state = state;
    }
    public RepoViewState getState() {
        return state;
    }
}
