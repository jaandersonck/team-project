package viewing;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.InvocationTargetException;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import auxillary_test_classes.TestDataCreator;
import interface_adapter.ViewManagerModel;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoVisualizerPresenter;
import use_case.repo_visualizer.RepoVisualizerInteractor;
import view.RepoView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class RepoViewTest {
    @BeforeEach
    void requireDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "RepoView creates a JFrame and needs a display.");
    }

    @Test
    void showsFirstCommitFromRepositoryHistory() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            RepoViewModel model = new RepoViewModel();
            RepoVisualizerPresenter presenter = new RepoVisualizerPresenter(new ViewManagerModel(), model);
            new RepoVisualizerInteractor(presenter, TestDataCreator::genTestTree).execute();

            RepoView view = new RepoView(model);
            try {
                JPanel firstRow = (JPanel) view.getContentPane().getComponent(0);
                JPanel firstCommit = (JPanel) firstRow.getComponent(0);
                JLabel author = (JLabel) firstCommit.getComponent(0);
                assertEquals("A1", author.getText().trim());
            }
            finally {
                view.dispose();
            }
        });
    }

    @Test
    void defaultViewHasNoCommitRows() throws InterruptedException, InvocationTargetException {
        SwingUtilities.invokeAndWait(() -> {
            RepoView view = new RepoView(new RepoViewModel());
            try {
                assertEquals(0, view.getContentPane().getComponentCount());
            }
            finally {
                view.dispose();
            }
        });
    }
}
