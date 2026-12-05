package viewing;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import auxillary_test_classes.TestDataCreator;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoVisualizerPresenter;
import use_case.repo_visualizer.RepoVisualizerInteractor;
import view.RepoView;
import static org.junit.jupiter.api.Assertions.*;

class RepoViewTest {
    @Test
    void updatesExistingPanelWhenHistoryArrives() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            RepoViewModel model = new RepoViewModel();
            RepoView view = new RepoView(model);
            assertTrue(labels(view).contains("No commits to display."));
            RepoVisualizerPresenter presenter = new RepoVisualizerPresenter(model);
            new RepoVisualizerInteractor(presenter, TestDataCreator::genTestTree).execute();
            assertTrue(labels(view).containsAll(List.of("A1", "B1", "C1", "D1")));
            assertFalse(labels(view).contains("No commits to display."));
        });
    }

    private List<String> labels(Container parent) {
        List<String> result = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (child instanceof JLabel) {
                result.add(((JLabel) child).getText().trim());
            } else if (child instanceof Container) {
                result.addAll(labels((Container) child));
            }
        }
        return result;
    }
}
