package use_case.repo_visualizer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import entity.Commit;
import entity.CommitTree;
import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;

public class RepoVisualizerInteractor implements RepoVisualizerInputBoundary {
    private final RepoVisualizerOutputBoundary presenter;
    private final RepoVisualizerDataAccessInterface data;

    public RepoVisualizerInteractor(RepoVisualizerOutputBoundary presenter, RepoVisualizerDataAccessInterface data) {
        this.presenter = presenter;
        this.data = data;
    }

    @Override
    public void execute() {
        execute(commit -> true);
    }

    public void execute(Predicate<Commit> visible) {
        List<List<CommitTree>> lanes = new ArrayList<>();
        CommitTree root = data.getViewingTree();
        if (root != null && root.isFakeRoot()) {
            for (CommitTree branch : root.getBranches()) {
                addLane(branch, 0, lanes);
            }
        } else if (root != null) {
            addLane(root, 0, lanes);
        }
        int height = lanes.stream().mapToInt(List::size).max().orElse(0);
        RepoVisualizerIntermediaryOutputData output = new RepoVisualizerIntermediaryOutputData(height, lanes.size());
        for (int x = 0; x < lanes.size(); x++) {
            List<CommitTree> lane = lanes.get(x);
            for (int y = 0; y < lane.size(); y++) {
                CommitTree node = lane.get(y);
                if (node != null && visible.test(node.getCommit())) {
                    output.graph[y][x] = node;
                }
            }
        }
        presenter.prepareView(new RepoVisualizerOutputData(output));
    }

    private void addLane(CommitTree node, int row, List<List<CommitTree>> lanes) {
        List<CommitTree> lane = new ArrayList<>(java.util.Collections.nCopies(row, null));
        lanes.add(lane);
        while (node != null) {
            lane.add(node);
            for (CommitTree branch : node.getBranches()) {
                addLane(branch, lane.size(), lanes);
            }
            node = node.getNextCommit();
        }
    }
}
