package view;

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
        add(new JLabel(commit.date.toString()));
    }
}
