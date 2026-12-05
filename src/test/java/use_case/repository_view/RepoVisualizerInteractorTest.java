package use_case.repository_view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import auxillary_test_classes.TestDataCreator;
import use_case.repo_visualizer.RepoVisualizerInteractor;
import use_case.repo_visualizer.RepoVisualizerOutputData;
import use_case.repo_visualizer.RepoVisualizerOutputDatum;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RepoVisualizerInteractorTest {
    @Test
    void branchedHistoryIncludesEveryCommitExactlyOnce() {
        List<RepoVisualizerOutputData> views = new ArrayList<>();
        RepoVisualizerInteractor interactor =
                new RepoVisualizerInteractor(views::add, TestDataCreator::genTestTree);

        interactor.execute();

        assertEquals(1, views.size());
        List<String> commits = new ArrayList<>();
        // The fixture uses each commit's ID as its author.
        for (RepoVisualizerOutputDatum[] row : views.get(0).panels) {
            for (RepoVisualizerOutputDatum panel : row) {
                if (!panel.isNull()) {
                    commits.add(panel.author);
                }
            }
        }
        Collections.sort(commits);
        assertEquals(List.of("A1", "A2", "A3", "B1", "B2", "C1", "D1"), commits);
    }
}
