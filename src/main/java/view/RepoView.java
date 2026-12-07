package view;

import java.awt.Component;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.BoxLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.text.DateFormat;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.repo_viewer.CommitInfo;
import interface_adapter.repo_viewer.RepoViewController;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoViewModelListener;

/**
 * The constructed view of the entire repository
*/
public class RepoView extends JPanel implements RepoViewModelListener, AppendableView {
    private static final int MAX_MESSAGE_COLUMNS = 60;

    private RepoViewModel model;
    private JPanel[] rows;
    private final CommitConnectionsPanel history = new CommitConnectionsPanel();
    private final DateFormat dates = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
    private RepoViewController controller;
    private final CommitGraphScrollPane scroll;

    public RepoView(RepoViewModel model) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        history.setLayout(new BoxLayout(history, BoxLayout.Y_AXIS));
        JPanel content = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        content.add(history);
        scroll = new CommitGraphScrollPane(content, history);
        scroll.setPreferredSize(new Dimension(800, 420));
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        add(scroll);
        this.model = model;
        model.addListener(this);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (controller != null) {
                    controller.execute();
                }
            }
        });
        constructView();
    }
    /**
     * Changes the controller to the one provided
     * @param controller The controller to be used
     */
    public void setController(RepoViewController controller) {
        this.controller = controller;
    }
    @Override
    /**
     * Appends panel, ensures appended panels are kept between view model updates
     */
    public void appendView(Component comp) {
        add(comp);
    }
    @Override
    public void appendView(Component comp, boolean first) {
        if (first) {
            add(comp, 0);
        } else {
            appendView(comp);
        }
        revalidate();
        repaint();
    }

    public void showMessage(String message) {
        history.removeAll();
        history.add(new JLabel(message));
        scroll.setCommitColumns(new CommitInfo[0][]);
        history.revalidate();
        history.repaint();
    }

    /**
     * Uses the view model to manufacture the repository view
     * @param model the view model
     */
    private void constructView() {
        if (model.getState() == null || model.getState().panels.length == 0) {
            showMessage("No commits to display.");
            return;
        }
        //find maximum width per column, all panels will be padded by this value to ensure a consistent display
        int[] maxWidth = findMaxWidthPerColumn();
        //Ensure at least one column has a width greater than 0
        int widthCheck = 0;
        for (int width : maxWidth) {
            widthCheck = Math.max(widthCheck, width);
        }
        if (widthCheck == 0) {
            showMessage("No commits to display.");
            return;
        }
        rows = new JPanel[model.getState().panels.length];
        for (int y = 0; y < rows.length; y++) { //begin creation of the frames to be viewed
            JPanel rowPanel = new JPanel();
            rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
            rows[y] = rowPanel;
            CommitInfo[] rowData = model.getState().panels[y];
            for (int x = 0; x < rowData.length; x++) {
                CommitInfo info = rowData[x];
                final int paddedWidth = maxWidth[x] + 1;
                String fAuthor = rightPad(info.author, ' ', paddedWidth);
                String fDate = rightPad("", ' ', paddedWidth);
                if (info.date != null) {
                    fDate = rightPad(dates.format(info.date), ' ', paddedWidth);
                }
                final int messageColumns = Math.max(1, Math.min(maxWidth[x], MAX_MESSAGE_COLUMNS));
                rowPanel.add(new CommitTreeNodePanel(
                        fAuthor, info.message, fDate, messageColumns, scroll.getCommitFontSize()));
            }
            history.addCommitRow(rowPanel, rowData);
        }
        scroll.setCommitColumns(model.getState().panels);
    }
    /**
     * Finds and returns maximum width per column from the view model state
     * <br>all panels will be padded by this value to ensure a consistent display
     * @return An int[] containing maximum widths per column
     */
    private int[] findMaxWidthPerColumn() {
        int rowNum = model.getState().panels.length;
        int columnNum = rowNum == 0 ? 0 : model.getState().panels[0].length;
        int[] maxWidth = new int[columnNum];
        for (int x = 0; x < columnNum; x++) { //select column, x value
            for (int y = 0; y < rowNum; y++) { //select row, y value
                CommitInfo info = model.getState().panels[y][x];
                maxWidth[x] = Math.max(maxWidth[x], info.author.length());
                maxWidth[x] = Math.max(maxWidth[x], Math.min(info.message.length(), MAX_MESSAGE_COLUMNS));
                if (info.date != null) {
                    maxWidth[x] = Math.max(maxWidth[x], dates.format(info.date).length());
                }
            }
        }
        return maxWidth;
    }
    /**
     * Runs upon an update to the listened to view model
     */
    @Override
    public void stateChanged() {
        history.removeAll();
        constructView();
        history.revalidate();
        history.repaint();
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
        for (int i = 0; i < length - str.length(); i++) {
            builder.append(padder);
        }
        return builder.toString();
    }
}
