package use_case.repo_visualizer;

import entity.CommitTree;

/**
 * Formatted CommitTrees to be converted into a final form for the GUI
 * <br> Recall, 2D arrays are organized as (y, x)
 */
public class RepoVisualizerIntermediaryOutputData {
    public final CommitTree[][] graph;
    public final int height;
    public final int width;
    public RepoVisualizerIntermediaryOutputData(int height, int width) {
        graph = new CommitTree[height][width];
        this.height = height;
        this.width = width;
    }
}
