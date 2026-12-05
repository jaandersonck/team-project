package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Rectangle;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

import interface_adapter.repo_viewer.CommitInfo;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoViewModelListener;

public class RepoView extends JPanel implements RepoViewModelListener, AppendableView {
    private final RepoViewModel model;
    private final JPanel history = new JPanel();
    private final JPanel footer = new JPanel();
    private final JComboBox<String> branches = new JComboBox<>();
    private boolean updatingBranches;

    public RepoView(RepoViewModel model) {
        super(new BorderLayout());
        this.model = model;
        model.addListener(this);

        final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEADING));
        final JLabel branchLabel = new JLabel("Branch");
        branchLabel.setLabelFor(branches);
        branches.setPrototypeDisplayValue("feature/repository-overview");
        branches.setEnabled(false);
        toolbar.add(branchLabel);
        toolbar.add(branches);
        toolbar.add(new JLabel("Latest 100 commits"));
        add(toolbar, BorderLayout.NORTH);

        history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        final JPanel content = new HistoryPanel();
        content.add(history, BorderLayout.NORTH);
        final JScrollPane scroll = new JScrollPane(
                content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
        stateChanged();
    }

    public void setBranches(List<String> names, String selected) {
        updatingBranches = true;
        branches.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
        branches.setSelectedItem(selected);
        branches.setEnabled(!names.isEmpty());
        updatingBranches = false;
    }

    public void onBranchSelected(Consumer<String> listener) {
        branches.addActionListener(event -> {
            final String selected = (String) branches.getSelectedItem();
            if (!updatingBranches && selected != null) {
                listener.accept(selected);
            }
        });
    }

    public void showMessage(String message) {
        history.removeAll();
        history.add(new JLabel(message));
        history.revalidate();
        history.repaint();
    }

    @Override
    public void appendView(Component component) {
        footer.add(component);
    }

    @Override
    public void stateChanged() {
        final List<CommitInfo> commits = new ArrayList<>();
        if (model.getState() != null) {
            for (CommitInfo[] row : model.getState().panels) {
                for (CommitInfo info : row) {
                    if (info.date != null || !info.author.isEmpty() || !info.message.isEmpty()) {
                        commits.add(info);
                    }
                }
            }
        }

        if (commits.isEmpty()) {
            showMessage("No commits to display.");
            return;
        }

        final Comparator<Date> newestFirst = Comparator.nullsLast(Comparator.reverseOrder());
        commits.sort(Comparator.comparing(info -> info.date, newestFirst));

        final DateFormat format =
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
        history.removeAll();
        for (CommitInfo info : commits) {
            final String date = info.date == null ? "" : format.format(info.date);
            history.add(new CommitTreeNodePanel(info.author, info.message, date));
        }
        history.revalidate();
        history.repaint();
    }

    /** Keeps wrapped messages within the viewport when the window is resized. */
    private static class HistoryPanel extends JPanel implements Scrollable {
        HistoryPanel() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(720, 380);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(20, visible.height - 20);
        }
    }
}
