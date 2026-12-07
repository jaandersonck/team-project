package interface_adapter.repo_viewer;

import use_case.repo_visualizer.RepoVisualizerOutputBoundary;
import use_case.repo_visualizer.RepoVisualizerOutputData;
import use_case.repo_visualizer.RepoVisualizerOutputDatum;

public class RepoVisualizerPresenter implements RepoVisualizerOutputBoundary { 
    private RepoViewModel viewModel;
    public RepoVisualizerPresenter(RepoViewModel viewModel) {
        this.viewModel = viewModel;
    }
    @Override 
    public void prepareView(RepoVisualizerOutputData data) {
        CommitInfo[][] panels = new CommitInfo[data.panels.length][];
        for(int i = 0; i < data.panels.length; i++) {
            panels[i] = new CommitInfo[data.panels[i].length];
            for(int x = 0; x < data.panels[i].length; x++) {
                RepoVisualizerOutputDatum datum = data.panels[i][x];
                panels[i][x] = new CommitInfo(
                        datum.author, datum.message, datum.date, datum.sha, datum.parentShas, datum.branchName);
            }
        }
        viewModel.setState(new RepoViewState(panels));
    }
}
