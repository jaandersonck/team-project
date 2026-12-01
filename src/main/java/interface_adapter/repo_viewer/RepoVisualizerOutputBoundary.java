package interface_adapter.repo_viewer;

import use_case.repo_visualizer.RepoVisualizerOutputData;

public interface RepoVisualizerOutputBoundary {
    public void prepareView(RepoVisualizerOutputData data);
}
