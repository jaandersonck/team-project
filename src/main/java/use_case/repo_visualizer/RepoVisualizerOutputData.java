package use_case.repo_visualizer;

import entity.CommitTree;
import view.CommitTreeNodePanel;

public class RepoVisualizerOutputData {
    public final CommitTreeNodePanel[][] panels;
    public RepoVisualizerOutputData(RepoVisualizerIntermediaryOutputData data) {
        panels = new CommitTreeNodePanel[data.graph.length][data.graph[0].length];
        for(int y = 0; y < data.graph.length; y++) {
            for(int x = 0; x < data.graph[y].length; x++) {
                CommitTree dat = data.graph[y][x];
                if(dat == null)
                    panels[y][x] = CommitTreeNodePanel.nullPanel();
                else
                    panels[y][x] = new CommitTreeNodePanel(dat.getCommit().author, dat.getCommit().message, dat.getCommit().date);
            }
        }
    }
}