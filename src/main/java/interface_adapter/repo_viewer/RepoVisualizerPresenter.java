package interface_adapter.repo_viewer;

import interface_adapter.ViewManagerModel;
import use_case.repo_visualizer.RepoVisualizerOutputData;
import use_case.repo_visualizer.RepoVisualizerOutputDatum;

public class RepoVisualizerPresenter implements RepoVisualizerOutputBoundary { 
    private ViewManagerModel viewManager;
    private RepoViewModel viewModel;
    public RepoVisualizerPresenter(ViewManagerModel viewManager, RepoViewModel viewModel) {
        this.viewManager = viewManager;
        this.viewModel = viewModel;
    }
    @Override 
    public void prepareView(RepoVisualizerOutputData data) {
        CommitInfo[][] panels = new CommitInfo[data.panels.length][data.panels[0].length];
        for(int i = 0; i < data.panels.length; i++)
            for(int x = 0; x < data.panels[i].length; x++) {
                RepoVisualizerOutputDatum datum = data.panels[i][x];
                panels[i][x] = new CommitInfo(datum.author, datum.message, datum.date);
            }
        viewModel.setState(new RepoViewState(panels));
        viewManager.setState(RepoViewModel.VIEW_STATE);
        viewManager.notifyViewChanged();
    }
}
