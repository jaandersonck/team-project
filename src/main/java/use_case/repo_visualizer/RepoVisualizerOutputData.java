package use_case.repo_visualizer;

import entity.CommitTree;

/**
 * RepoVisualizerOutputData, formatted CommitTree to be converted into panels for the GUI
 * <br> Recall, 2D arrays are organized as (y, x)
 */
public class RepoVisualizerOutputData {
    public final CommitTree[][] graph;
    public final int width;
    public final int height;
    public RepoVisualizerOutputData(int height, int width) {
        graph = new CommitTree[height][width];
        this.width = width;
        this.height = height;
    }
}