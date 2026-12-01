package view;

import java.util.ArrayList;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import entity.Commit;
import entity.CommitTree;

/**
 * CommitTreeNodePanel, panel that displays commit data
*/
public class CommitTreeNodePanel extends JPanel {
    
    public CommitTreeNodePanel(CommitTree treeNode) {
        this(treeNode.getCommit());
    }
    public CommitTreeNodePanel(Commit commit) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(new JLabel(commit.author));
        add(new JLabel(commit.message));
        if(commit.date != null) //this is largely for testing purposes
            add(new JLabel(commit.date.toString()));
        else 
            add(new JLabel(""));
    }
    private CommitTreeNodePanel() {
        this(new Commit("", new ArrayList<String>(), "", "", null));
    }
    /**
     * Meant to fill space to square out view
     * @return empty panel
     */
    public static CommitTreeNodePanel nullPanel() {
        return new CommitTreeNodePanel();
    }
}
