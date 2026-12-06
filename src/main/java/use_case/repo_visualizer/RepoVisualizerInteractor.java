package use_case.repo_visualizer;

import java.util.List;

import entity.CommitTree;
import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;

/**
 * VisualizerInteractor, prepares viewing tree for viewing
*/
public class RepoVisualizerInteractor implements RepoVisualizerInputBoundary {

    private RepoVisualizerOutputBoundary presenter;
    private RepoVisualizerDataAccessInterface data;
    public RepoVisualizerInteractor(RepoVisualizerOutputBoundary presenter, RepoVisualizerDataAccessInterface data) {
        this.presenter = presenter;
        this.data = data;
    }
    /**
     * Produces a graph by which may be turned into a GUI panel by a presenter
     * @param data The data given to run the interactor using
     * @see use_case.repo_visualizer.RepoVisualizerInputBoundary#execute(use_case.repo_visualizer.RepoVisualizerDataAccessInterface)
     */
    @Override
    public void execute() {
        CommitTree viewing = data.getViewingTree();
        int width = viewing == null ? 0 : viewing.findWidth();
        int depth = viewing == null ? 0 : viewing.findDepth();
        RepoVisualizerIntermediaryOutputData output = new RepoVisualizerIntermediaryOutputData(depth, width);
        // The synthetic root sits outside the grid; its children start at (0, 0).
        int start = viewing != null && viewing.isFakeRoot() ? -1 : 0;
        executeHelper(start, start, viewing, output);
        RepoVisualizerOutputData out = new RepoVisualizerOutputData(output, viewing);
        presenter.prepareView(out);
    }
    //branchY, the
    private void executeHelper(int xPos, int yPos, CommitTree viewingTree, RepoVisualizerIntermediaryOutputData outputData) {
        int offset = xPos + 1; // Reserve each side branch its own columns.
        while(viewingTree != null) {
            if (!viewingTree.isFakeRoot()) {
                outputData.graph[yPos][xPos] = viewingTree;
            }
            List<CommitTree> branches = viewingTree.getBranches();
            for(int i = 0; i < branches.size(); i++) {
                executeHelper(offset, yPos + 1, branches.get(i), outputData);
                offset += branches.get(i).findWidth();
            }
            viewingTree = viewingTree.getNextCommit();
            yPos++;
        }
    }
}
