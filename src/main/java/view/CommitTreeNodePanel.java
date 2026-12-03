package view;

import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Panel that displays commit data
 */
public class CommitTreeNodePanel extends JPanel {

    public CommitTreeNodePanel(String author, String message, String date) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel[] fields = {
            new JLabel(author),
            new JLabel(message),
            new JLabel(date)
        };
        //Text must be monospaced for correct formatting
        for (JLabel field : fields) {
            field.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            add(field);
        }
    }
}
