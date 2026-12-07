package use_case.repo_visualizer;

import java.util.Map;

import entity.Commit;
import entity.CommitTree;

/**
 * Final form for data to be given to the presenter
 */
public class RepoVisualizerOutputData {
    public final RepoVisualizerOutputDatum[][] panels;
    public RepoVisualizerOutputData(RepoVisualizerIntermediaryOutputData data) {
        this(data, null);
    }

    public RepoVisualizerOutputData(RepoVisualizerIntermediaryOutputData data, CommitTree history) {
        final Map<String, String> names = MergedBranchNames.from(history);
        panels = new RepoVisualizerOutputDatum[data.graph.length][data.width];
        for (int y = 0; y < data.graph.length; y++) {
            for (int x = 0; x < data.graph[y].length; x++) {
                CommitTree dat = data.graph[y][x];
                if (dat == null) {
                    panels[y][x] = RepoVisualizerOutputDatum.nullDatum();
                } else {
                    final Commit commit = dat.getCommit();
                    panels[y][x] = new RepoVisualizerOutputDatum(
                            commit.author, commit.message, commit.date, commit.sha, commit.parentShas,
                            names.getOrDefault(commit.sha, dat.getBranchName()));
                }
            }
        }
    }
}
