package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoViewModelListener;

public class RepoView extends JPanel implements RepoViewModelListener, AppendableView {
    public static final String ALL_BRANCHES = "All branches";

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
        toolbar.add(new JLabel("Up to 100 commits per branch"));
        add(toolbar, BorderLayout.NORTH);

        history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        final JPanel content = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        content.add(history);
        final JScrollPane scroll = new JScrollPane(
                content,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setPreferredSize(new Dimension(800, 420));
        scroll.getVerticalScrollBar().setUnitIncrement(24);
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
        if (model.getState() == null) {
            showMessage("No commits to display.");
            return;
        }

        final CommitGraphPanel graph = new CommitGraphPanel(model.getState().panels);
        if (graph.getComponentCount() == 0) {
            showMessage("No commits to display.");
            return;
        }

        history.removeAll();
        history.add(graph);
        history.revalidate();
        history.repaint();
    }
}
