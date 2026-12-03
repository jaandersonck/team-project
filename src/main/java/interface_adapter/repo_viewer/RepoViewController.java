package interface_adapter.repo_viewer;

import use_case.repo_visualizer.RepoVisualizerInputBoundary;

public class RepoViewController {
    private final RepoVisualizerInputBoundary interactor;
    public RepoViewController(RepoVisualizerInputBoundary interactor) {
        this.interactor = interactor;
    }
    public void execute() {
        interactor.execute();
    }
}
