package view;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.text.DateFormat;
import java.util.HashMap;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import interface_adapter.repo_viewer.CommitInfo;

/** Uses the visualizer's row/column positions and Git parent IDs to draw the history. */
final class CommitGraphPanel extends JPanel {
    static final int WIDTH = 260;
    private static final int MIN_HEIGHT = 64;
    private static final int COLUMN_GAP = 36;
    private static final int ROW_GAP = 34;
    private final Map<String, Point> positions = new HashMap<>();
    private final Map<Integer, Integer> rowHeights = new HashMap<>();
    private final CommitInfo[][] commits;

    CommitGraphPanel(CommitInfo[][] commits) {
        super(null);
        this.commits = commits;
        final DateFormat dates = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
        int right = 0;
        int bottom = 0;
        for (CommitInfo[] row : commits) {
            final JPanel rowPanel = new JPanel();
            rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
            rowPanel.setOpaque(false);
            final int y = bottom + ROW_GAP;
            int rowHeight = MIN_HEIGHT;
            boolean occupied = false;
            for (int column = 0; column < row.length; column++) {
                final CommitInfo info = row[column];
                if (info.sha == null && info.author.isEmpty() && info.message.isEmpty() && info.date == null) {
                    rowPanel.add(Box.createHorizontalStrut(WIDTH + COLUMN_GAP));
                    continue;
                }

                final int x = COLUMN_GAP + column * (WIDTH + COLUMN_GAP);
                final String date = info.date == null ? "" : dates.format(info.date);
                final CommitTreeNodePanel card = new CommitTreeNodePanel(info.author, info.message, date);
                card.setToolTipText(info.branch);
                final Dimension size = new Dimension(WIDTH, card.getPreferredSize().height);
                rowHeight = Math.max(rowHeight, size.height);
                card.setPreferredSize(size);
                card.setMinimumSize(size);
                card.setMaximumSize(new Dimension(WIDTH, Integer.MAX_VALUE));
                rowPanel.add(card);
                rowPanel.add(Box.createHorizontalStrut(COLUMN_GAP));
                if (info.sha != null) {
                    positions.put(info.sha, new Point(x, y));
                }
                occupied = true;
                right = Math.max(right, x + WIDTH);
            }
            if (occupied) {
                rowPanel.setBounds(COLUMN_GAP, y, row.length * (WIDTH + COLUMN_GAP), rowHeight);
                add(rowPanel);
                rowHeights.put(y, rowHeight);
                bottom = y + rowHeight;
            }
        }
        setPreferredSize(new Dimension(right + COLUMN_GAP, bottom + ROW_GAP));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        final Graphics2D pen = (Graphics2D) graphics.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setStroke(new BasicStroke(2));
        for (CommitInfo[] row : commits) {
            for (CommitInfo info : row) {
                final Point child = positions.get(info.sha);
                if (child == null) {
                    continue;
                }
                for (String parentSha : info.parentShas) {
                    final Point parent = positions.get(parentSha);
                    if (parent != null) {
                        drawEdge(pen, parent, child);
                    }
                }
            }
        }
        pen.dispose();
    }

    private void drawEdge(Graphics2D pen, Point parent, Point child) {
        final int fromX = parent.x + WIDTH / 2;
        final int toX = child.x + WIDTH / 2;
        final int fromY = parent.y + rowHeights.get(parent.y);
        final int toY = child.y;
        pen.setColor(getForeground());
        if (fromX == toX && toY - fromY == ROW_GAP) {
            pen.drawLine(fromX, fromY, toX, toY);
        }
        else {
            // Route longer edges through the gutters so they never cross a commit card.
            final int gutter = child.x - COLUMN_GAP / 2;
            final int exit = fromY + ROW_GAP / 3;
            final int entry = toY - ROW_GAP / 3;
            pen.drawPolyline(new int[]{fromX, fromX, gutter, gutter, toX, toX},
                    new int[]{fromY, exit, exit, entry, entry, toY}, 6);
        }
        pen.fillPolygon(new int[]{toX - 4, toX + 4, toX}, new int[]{toY - 7, toY - 7, toY}, 3);
    }
}
