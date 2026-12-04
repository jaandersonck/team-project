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
        //Depth defines the "height" of the repo (ie how many commits deep the furthest branch goes)
        //the number of branches defines the "width," each branch needs a separate column, 1 is added to account for the empty node
        int width = viewing.findAllBranches().size();
        int depth = viewing.findDepth() + 1;
        RepoVisualizerIntermediaryOutputData output = new RepoVisualizerIntermediaryOutputData(depth, width);
        executeHelper(0, 0, viewing, output);
        RepoVisualizerOutputData out = new RepoVisualizerOutputData(output);
        presenter.prepareView(out);
    }
    //branchY, the 
    private void executeHelper(int xPos, int yPos, CommitTree viewingTree, RepoVisualizerIntermediaryOutputData outputData) {
        while(viewingTree != null) {
            outputData.graph[yPos][xPos] = viewingTree;
            List<CommitTree> branches = viewingTree.getBranches();
            int offset = xPos + 1; //offset for branches
            for(int i = 0; i < branches.size(); i++) {
                //Swap to yPos+1 to to move branches to the row below, currently branches are arranged laterally
                executeHelper(offset, yPos, branches.get(i), outputData);   
                offset += branches.get(i).findAllBranches().size();
            }
            viewingTree = viewingTree.getNextCommit();
            yPos++;
        }
    }
}
