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
                panels[y][x] = dat == null? CommitTreeNodePanel.nullPanel() : new CommitTreeNodePanel(dat);
            }
        }
    }
}