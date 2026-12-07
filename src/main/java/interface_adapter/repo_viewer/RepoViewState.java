package interface_adapter.repo_viewer;


public class RepoViewState {
    public final CommitInfo[][] panels;
    public RepoViewState(CommitInfo[][] panels) {
        this.panels = panels;
    }
}
