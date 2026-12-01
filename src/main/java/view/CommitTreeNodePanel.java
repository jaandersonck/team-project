package view;

import java.util.Date;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * CommitTreeNodePanel, panel that displays commit data
*/
public class CommitTreeNodePanel extends JPanel {

    public CommitTreeNodePanel(String author, String message, Date date) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(new JLabel(author));
        add(new JLabel(message));
        if(date != null) //this is largely for testing purposes
            add(new JLabel(date.toString()));
        else 
            add(new JLabel(""));
    }
    private CommitTreeNodePanel() {
        this("", "", null);
    }
    /**
     * Meant to fill space to square out view
     * @return empty panel
     */
    public static CommitTreeNodePanel nullPanel() {
        return new CommitTreeNodePanel();
    }
}
