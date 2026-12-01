package use_case.repo_visualizer;

import entity.CommitTree;

/**
 * Final form for data to be given to the presenter 
 */
public class RepoVisualizerOutputData {
    public final RepoVisualizerOutputDatum[][] panels;
    public RepoVisualizerOutputData(RepoVisualizerIntermediaryOutputData data) {
        panels = new RepoVisualizerOutputDatum[data.graph.length][data.graph[0].length];
        for(int y = 0; y < data.graph.length; y++) {
            for(int x = 0; x < data.graph[y].length; x++) {
                CommitTree dat = data.graph[y][x];
                if (dat == null)
                    panels[y][x] = RepoVisualizerOutputDatum.nullDatum();
                else
                    panels[y][x] = new RepoVisualizerOutputDatum(dat.getCommit().author, dat.getCommit().message, dat.getCommit().date);
            }
        }
    }
}