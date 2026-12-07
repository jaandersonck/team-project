package view;

import interface_adapter.pull_requests.PullRequestRow;
import interface_adapter.pull_requests.PullRequestsState;
import interface_adapter.pull_requests.PullRequestsViewModel;
import interface_adapter.pull_requests.PullRequestsViewModelListener;

import javax.swing.*;
import java.awt.*;

/**
 * View displaying the open pull requests of a repository.
 */
public class PullRequestsView extends JPanel
        implements PullRequestsViewModelListener {

    private final PullRequestsViewModel viewModel;
    private final JPanel pullRequestsPanel = new JPanel();
    private final JLabel title = new JLabel("Open Pull Requests");

    public PullRequestsView(PullRequestsViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        this.setLayout(new BorderLayout());

        title.setHorizontalAlignment(SwingConstants.CENTER);
        this.add(title, BorderLayout.NORTH);

        pullRequestsPanel.setLayout(
                new BoxLayout(pullRequestsPanel, BoxLayout.Y_AXIS));

        this.add(new JScrollPane(pullRequestsPanel),
                BorderLayout.CENTER);
    }

    @Override
    public void stateChanged() {
        final PullRequestsState state = viewModel.getState();

        pullRequestsPanel.removeAll();

        if (state.getErrorMessage() != null
                && !state.getErrorMessage().isBlank()) {

            pullRequestsPanel.add(
                    new JLabel(state.getErrorMessage()));
        }
        else if (state.getPullRequests().isEmpty()) {
            pullRequestsPanel.add(
                    new JLabel("No open pull requests"));
        }
        else {
            for (PullRequestRow row : state.getPullRequests()) {
                addPullRequestRow(row);
            }
        }

        pullRequestsPanel.revalidate();
        pullRequestsPanel.repaint();
    }

    /**
     * Adds an individual pull request to the view.
     * @param row the formatted pull request
     */
    private void addPullRequestRow(PullRequestRow row) {
        final JPanel rowPanel = new JPanel();

        rowPanel.setLayout(
                new BoxLayout(rowPanel, BoxLayout.Y_AXIS));

        final JLabel titleBar = new JLabel(row.getTitleBar());
        final JLabel body = new JLabel(row.getBody());

        titleBar.setFont(
                titleBar.getFont().deriveFont(Font.BOLD));

        rowPanel.add(titleBar);
        rowPanel.add(body);

        rowPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        pullRequestsPanel.add(rowPanel);
        pullRequestsPanel.add(new JSeparator());
    }
}
