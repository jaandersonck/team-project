package view;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import interface_adapter.repo_viewer.CommitInfo;

/** Draws links between commit cards using the space between rows and columns. */
final class CommitConnectionsPanel extends JPanel {
    private static final int COLUMN_GAP = 20;
    private static final int ROW_GAP = 12;
    private static final int ARROW_LENGTH = 6;
    private static final int ARROW_HALF_HEIGHT = 3;

    private final Map<String, Component> cardsBySha = new HashMap<>();
    private final List<ParentLink> links = new ArrayList<>();

    void addCommitRow(JPanel row, CommitInfo[] commits) {
        row.setBorder(BorderFactory.createEmptyBorder(ROW_GAP, 0, 0, 0));
        final Component[] cards = row.getComponents();
        for (int column = 0; column < cards.length; column++) {
            row.add(Box.createHorizontalStrut(COLUMN_GAP), 2 * column);
            final CommitInfo commit = commits[column];
            if (commit.sha != null) {
                cardsBySha.put(commit.sha, cards[column]);
                for (String parentSha : commit.parentShas) {
                    links.add(new ParentLink(parentSha, cards[column]));
                }
            }
        }
        add(row);
    }

    @Override
    public void removeAll() {
        super.removeAll();
        cardsBySha.clear();
        links.clear();
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        final Graphics arrows = graphics.create();
        arrows.setColor(getForeground());
        for (ParentLink link : links) {
            final Component parent = cardsBySha.get(link.parentSha);
            if (parent != null) {
                drawArrow(arrows, parent, link.child);
            }
        }
        arrows.dispose();
    }

    private void drawArrow(Graphics graphics, Component parent, Component child) {
        final Point start = SwingUtilities.convertPoint(parent, 0, parent.getHeight() / 2, this);
        final Point end = SwingUtilities.convertPoint(child, -1, child.getHeight() / 2, this);
        final int startLane = start.x - COLUMN_GAP / 2;
        final int endLane = end.x + 1 - COLUMN_GAP / 2;
        graphics.drawLine(start.x - 1, start.y, startLane, start.y);
        if (startLane == endLane) {
            graphics.drawLine(startLane, start.y, endLane, end.y);
        }
        else {
            final int rowGapY = SwingUtilities.convertPoint(child.getParent(), 0, ROW_GAP / 2, this).y;
            graphics.drawLine(startLane, start.y, startLane, rowGapY);
            graphics.drawLine(startLane, rowGapY, endLane, rowGapY);
            graphics.drawLine(endLane, rowGapY, endLane, end.y);
        }
        graphics.drawLine(endLane, end.y, end.x, end.y);
        graphics.fillPolygon(
                new int[]{end.x, end.x - ARROW_LENGTH, end.x - ARROW_LENGTH},
                new int[]{end.y, end.y - ARROW_HALF_HEIGHT, end.y + ARROW_HALF_HEIGHT}, 3);
    }

    private static final class ParentLink {
        private final String parentSha;
        private final Component child;

        private ParentLink(String parentSha, Component child) {
            this.parentSha = parentSha;
            this.child = child;
        }
    }
}
