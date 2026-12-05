package view;

import java.awt.Rectangle;
import javax.swing.JPanel;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.SwingUtilities;

import interface_adapter.repo_viewer.CommitInfo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommitGraphPanelTest {
    @Test
    void drawsForkAndMergeOnlyBetweenVisibleParentsAndChildren() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final CommitInfo empty = new CommitInfo("", "", null);
            final CommitInfo[][] grid = {
                {commit("root"), empty},
                {commit("main", "root"), commit("feature", "root")},
                {commit("merge", "main", "feature"), empty}
            };
            final CommitGraphPanel graph = new CommitGraphPanel(grid);
            final Rectangle main = cardBounds(graph, 1, 0);
            final Rectangle feature = cardBounds(graph, 1, 2);
            assertEquals(main.y, feature.y);
            assertTrue(feature.x > main.x);

            final BufferedImage connected = render(graph);
            final int forkX = feature.x + feature.width / 2;
            final int forkY = feature.y - 4;
            final int mergeY = feature.y + feature.height + 4;
            final int background = graph.getBackground().getRGB();
            assertNotEquals(background, connected.getRGB(forkX, forkY));
            assertNotEquals(background, connected.getRGB(forkX, mergeY));

            grid[0][0] = empty;
            grid[2][0] = empty;
            final CommitGraphPanel filtered = new CommitGraphPanel(grid);
            final Rectangle remaining = cardBounds(filtered, 0, 2);
            assertEquals(background, render(filtered).getRGB(forkX, remaining.y - 4));
        });
    }

    private static Rectangle cardBounds(CommitGraphPanel graph, int rowIndex, int componentIndex) {
        final JPanel row = (JPanel) graph.getComponent(rowIndex);
        row.doLayout();
        return SwingUtilities.convertRectangle(row, row.getComponent(componentIndex).getBounds(), graph);
    }

    private static CommitInfo commit(String sha, String... parents) {
        return new CommitInfo("Author", sha, null, sha, List.of(parents), "branch");
    }

    private static BufferedImage render(CommitGraphPanel graph) {
        graph.setSize(graph.getPreferredSize());
        final BufferedImage image = new BufferedImage(graph.getWidth(), graph.getHeight(), BufferedImage.TYPE_INT_RGB);
        final Graphics2D graphics = image.createGraphics();
        graph.paint(graphics);
        graphics.dispose();
        return image;
    }
}
