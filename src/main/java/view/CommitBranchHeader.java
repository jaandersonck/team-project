package view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.swing.CellRendererPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

import interface_adapter.repo_viewer.CommitInfo;

/** Draws a compact tab above each populated graph column. */
final class CommitBranchHeader extends JPanel {
    private final CommitConnectionsPanel history;
    private final JLabel label = new JLabel("", SwingConstants.CENTER);
    private final CellRendererPane renderer = new CellRendererPane();
    private final List<String> titles = new ArrayList<>();

    CommitBranchHeader(CommitConnectionsPanel history) {
        this.history = history;
        add(renderer);
        label.setFont(UIManager.getFont("TableHeader.font"));
        setToolTipText("");
    }

    void setCommitColumns(CommitInfo[][] commits) {
        final List<Set<String>> names = new ArrayList<>();
        for (CommitInfo[] row : commits) {
            for (int column = 0; column < row.length; column++) {
                if (column == names.size()) {
                    names.add(new LinkedHashSet<>());
                }
                final CommitInfo commit = row[column];
                if (commit.sha != null) {
                    names.get(column).add(commit.branchName == null ? "" : commit.branchName);
                }
            }
        }
        titles.clear();
        for (int column = 0; column < names.size(); column++) {
            final Set<String> columnNames = names.get(column);
            final boolean populated = !columnNames.isEmpty();
            columnNames.remove("");
            final String fallback = populated ? "History lane " + (column + 1) : "";
            titles.add(columnNames.isEmpty() ? fallback : String.join(" / ", columnNames));
        }
        revalidate();
        repaint();
    }

    boolean hasCommits() {
        return titles.stream().anyMatch(title -> !title.isEmpty());
    }

    @Override
    public Dimension getPreferredSize() {
        final int height = hasCommits() ? label.getPreferredSize().height + 8 : 0;
        return new Dimension(history.getPreferredSize().width, height);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        for (int column = 0; column < titles.size(); column++) {
            final Component card = cardInFirstRow(column);
            if (card != null && !titles.get(column).isEmpty()) {
                final int x = columnStart(card);
                label.setText(titles.get(column));
                renderer.paintComponent(graphics, label, this, x + 2, 0, Math.max(0, card.getWidth() - 4), getHeight());
                graphics.setColor(getForeground());
                graphics.drawLine(x, getHeight() - 1, x + card.getWidth() - 1, getHeight() - 1);
            }
        }
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        for (int column = 0; column < titles.size(); column++) {
            final Component card = cardInFirstRow(column);
            if (card != null && event.getX() >= columnStart(card)
                    && event.getX() < columnStart(card) + card.getWidth() && !titles.get(column).isEmpty()) {
                return titles.get(column);
            }
        }
        return null;
    }

    private Component cardInFirstRow(int column) {
        if (history.getComponentCount() == 0 || !(history.getComponent(0) instanceof Container)) {
            return null;
        }
        final Container row = (Container) history.getComponent(0);
        final int cardIndex = column * 2 + 1; // Each card follows the arrow gutter.
        return cardIndex < row.getComponentCount() ? row.getComponent(cardIndex) : null;
    }

    private int columnStart(Component card) {
        return history.getX() + card.getParent().getX() + card.getX();
    }
}
