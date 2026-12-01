package use_case.repo_visualizer;

import entity.CommitTree;
import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;

/**
 * VisualizerInteractor, prepares viewing tree for viewing
*/
public class RepoVisualizerInteractor implements RepoVisualizerInputBoundary {

    private RepoVisualizerOutputBoundary presenter;
    public RepoVisualizerInteractor(RepoVisualizerOutputBoundary presenter) {
        this.presenter = presenter;
    }
    //TODO:FINISH
    @Override 
    public void execute(RepoVisualizerDataAccessInterface data) {
        CommitTree viewing = data.getViewingTree();
        //Depth defines the "height" of the repo (ie how many commits deep the furthest branch goes)
        //the number of branches defines the "width," each branch needs a separate column, 1 is added to account for the empty node
        int width = viewing.getBranches().size();
        int depth = viewing.findDepth() + 1;
        int mainBranchPosition = width / 2;
        RepoVisualizerOutputData output = new RepoVisualizerOutputData(depth, width);
        for(int y = 0; y < output.height; y++) {
            if (y == 0) //empty node handling
                output.graph[y][mainBranchPosition] = viewing;
            
        }
        presenter.prepareView(output);
    }
}
