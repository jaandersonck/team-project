package view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.event.KeyEvent;

import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

import interface_adapter.repo_viewer.CommitInfo;

/** Keeps the branch header pinned and zooms the history around the pointer. */
final class CommitGraphScrollPane extends JScrollPane {
    private static final int DEFAULT_FONT_SIZE = 12;
    private static final int MIN_FONT_SIZE = 8;
    private static final int MAX_FONT_SIZE = 26;
    private static final int ZOOM_STEP = 1;

    private final CommitConnectionsPanel history;
    private final CommitBranchHeader header;
    private final KeyEventDispatcher zoomKeys = this::dispatchZoomKey;
    private int commitFontSize = DEFAULT_FONT_SIZE;

    CommitGraphScrollPane(Component content, CommitConnectionsPanel history) {
        super(content);
        this.history = history;
        header = new CommitBranchHeader(history);
        setColumnHeaderView(header);
    }

    int getCommitFontSize() {
        return commitFontSize;
    }

    void setCommitColumns(CommitInfo[][] commits) {
        header.setCommitColumns(commits);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(zoomKeys);
    }

    @Override
    public void removeNotify() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(zoomKeys);
        super.removeNotify();
    }

    private boolean dispatchZoomKey(KeyEvent event) {
        if (event.getID() != KeyEvent.KEY_PRESSED || !isShowing()
                || KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusedWindow()
                    != SwingUtilities.getWindowAncestor(this)
                || event.isControlDown() || event.isAltDown() || event.isMetaDown()
                || (event.getComponent() instanceof JTextComponent
                    && ((JTextComponent) event.getComponent()).isEditable())) {
            return false;
        }
        final int step = zoomStep(event);
        if (step == 0) {
            return false;
        }
        final Point mouse = getMousePosition();
        if (mouse == null) {
            return false;
        }
        final JViewport viewport = getViewport();
        final Point pointer = SwingUtilities.convertPoint(this, mouse, viewport);
        pointer.x = clampOffset(pointer.x, viewport.getWidth() - 1);
        pointer.y = clampOffset(pointer.y, viewport.getHeight() - 1);
        return zoomAt(pointer, step);
    }

    static int zoomStep(KeyEvent event) {
        final int code = event.getKeyCode();
        if (event.getKeyChar() == '+' || code == KeyEvent.VK_PLUS || code == KeyEvent.VK_ADD
                || code == KeyEvent.VK_EQUALS) {
            return ZOOM_STEP;
        }
        if (event.getKeyChar() == '-' || code == KeyEvent.VK_MINUS || code == KeyEvent.VK_SUBTRACT) {
            return -ZOOM_STEP;
        }
        return 0;
    }

    boolean zoomAt(Point pointer, int fontStep) {
        if (!header.hasCommits()) {
            return false;
        }
        final int nextSize = Math.max(MIN_FONT_SIZE, Math.min(MAX_FONT_SIZE, commitFontSize + fontStep));
        if (nextSize == commitFontSize) {
            return true;
        }

        final JViewport viewport = getViewport();
        final Container content = (Container) viewport.getView();
        final Point anchor = SwingUtilities.convertPoint(viewport, pointer, history);
        final Dimension oldSize = history.getPreferredSize();
        int rowIndex = 0;
        while (rowIndex < history.getComponentCount() - 1
                && anchor.y >= rowBottom(history.getComponent(rowIndex))) {
            rowIndex++;
        }
        final Component oldRow = history.getComponent(rowIndex);
        final double rowFraction = (anchor.y - oldRow.getY()) / (double) Math.max(1, oldRow.getHeight());

        commitFontSize = nextSize;
        // Resize the existing cards so the focused message field stays mounted.
        for (Component row : history.getComponents()) {
            final Container cards = (Container) row;
            for (int index = 1; index < cards.getComponentCount(); index += 2) {
                ((CommitTreeNodePanel) cards.getComponent(index)).setCommitFontSize(nextSize);
            }
            cards.invalidate();
        }
        history.invalidate();
        doLayout();
        viewport.doLayout();
        content.doLayout();
        history.doLayout();

        final Component newRow = history.getComponent(rowIndex);
        final double widthRatio = history.getPreferredSize().width / (double) Math.max(1, oldSize.width);
        final Point target = SwingUtilities.convertPoint(history,
                (int) Math.round(anchor.x * widthRatio),
                newRow.getY() + (int) Math.round(rowFraction * newRow.getHeight()), content);
        final Dimension extent = viewport.getExtentSize();
        viewport.setViewPosition(new Point(
                clampOffset(target.x - pointer.x, content.getWidth() - extent.width),
                clampOffset(target.y - pointer.y, content.getHeight() - extent.height)));
        header.repaint();
        return true;
    }

    private static int rowBottom(Component row) {
        return row.getY() + row.getHeight();
    }

    private static int clampOffset(int offset, int max) {
        return Math.max(0, Math.min(offset, max));
    }
}
