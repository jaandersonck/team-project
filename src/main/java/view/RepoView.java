package view;

import java.awt.Component;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

import interface_adapter.repo_viewer.CommitInfo;
import interface_adapter.repo_viewer.RepoViewController;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoViewModelListener;

/**
 * The constructed view of the entire repository
*/
public class RepoView extends JFrame implements RepoViewModelListener, AppendableView {
    private RepoViewModel model;
    private JPanel[] rows;
    private ArrayList<Component> appendedPanels = new ArrayList<Component>();
    private RepoViewController controller;

    public RepoView(RepoViewModel model) {
        this.model = model;
        model.addListener(this);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if(controller != null)
                    controller.execute();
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
        appendedPanels.add(comp);
        add(comp);
    }
    /**
     * Uses the view model to manufacture the repository view
     * @param model the view model
     */
    private void constructView() {
        if(model.getState() == null)
            return;
        //find maximum width, all panels will be padded by this value to ensure a consistent display
        int maxWidth = 0;
        for (CommitInfo[] infoRow : model.getState().panels) {
            for (CommitInfo commitInfo : infoRow) {
                maxWidth = Math.max(maxWidth, commitInfo.author.length());
                maxWidth = Math.max(maxWidth, commitInfo.message.length());
                if (commitInfo.date != null)
                    maxWidth = Math.max(maxWidth, commitInfo.date.toString().length());
            }
        }
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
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
                    fDate = rightPad(info.date.toString(), ' ', maxWidth);
                rowPanel.add(new CommitTreeNodePanel(fAuthor, fMessage, fDate));
            }
            add(rowPanel);
        }
        for (Component component : appendedPanels) //Reapply appended panels
            add(component);
    }
    /**
     * Runs upon an update to the listened to view model
     */
    @Override 
    public void stateChanged() {
        this.removeAll();
        constructView();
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
