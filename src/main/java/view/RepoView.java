package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.text.DateFormat;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import interface_adapter.repo_viewer.CommitInfo;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoViewModelListener;

public class RepoView extends JPanel implements RepoViewModelListener, AppendableView {
    public static final String ALL_BRANCHES = "All branches";

    private JPanel[] rows;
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

        history.removeAll();
        constructView();
        history.revalidate();
        history.repaint();
    }

    /** Builds the rows and branch columns using the repository visualizer's layout. */
    private void constructView() {
        //find maximum width, all panels will be padded by this value to ensure a consistent display
        final DateFormat dates = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
        int maxWidth = 0;
        for (CommitInfo[] infoRow : model.getState().panels) {
            for (CommitInfo commitInfo : infoRow) {
                maxWidth = Math.max(maxWidth, commitInfo.author.length());
                maxWidth = Math.max(maxWidth, commitInfo.message.length());
                if (commitInfo.date != null)
                    maxWidth = Math.max(maxWidth, dates.format(commitInfo.date).length());
            }
        }

        if (maxWidth == 0) {
            showMessage("No commits to display.");
            return;
        }
        rows = new JPanel[model.getState().panels.length];
        for(int y = 0; y < rows.length; y++) { //begin creation of the frames to be viewed
            JPanel rowPanel = new JPanel();
            rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
            rows[y] = rowPanel;
            CommitInfo[] rowData = model.getState().panels[y];
            for(int x = 0; x < rowData.length; x++) {
                CommitInfo info = rowData[x];
                String fAuthor = rightPad(info.author, ' ', maxWidth);
                String fMessage = rightPad(info.message, ' ', maxWidth);
                String fDate = rightPad("", ' ', maxWidth);
                if(info.date != null)
                    fDate = rightPad(dates.format(info.date), ' ', maxWidth);
                rowPanel.add(new CommitTreeNodePanel(fAuthor, fMessage, fDate));
            }
            history.add(rowPanel);
        }
    }

    /**
     * Appends characters to the right of a string until its length is equivalent to the given value
     * @param str The string to pad
     * @param padder The character to pad the string with
     * @param length Target string length
     * @return The padded string
     */
    private static String rightPad(String str, char padder, int length) {
        StringBuilder builder = new StringBuilder(str);
        for (int i = 0; i < length - str.length(); i++)
            builder.append(padder);
        return builder.toString();
    }
}
