package view;

import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Panel that displays commit data
 */
public class CommitTreeNodePanel extends JPanel {

    public CommitTreeNodePanel(String author, String message, String date) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        final Font font = new Font(Font.MONOSPACED, Font.PLAIN, 12);
        final JLabel authorLabel = new JLabel(author);
        final JLabel dateLabel = new JLabel(date);
        authorLabel.setFont(font);
        dateLabel.setFont(font);

        final JTextArea description = new JTextArea(message);
        description.setFont(font);
        description.setEditable(false);
        description.setOpaque(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setAlignmentX(LEFT_ALIGNMENT);
        description.setSize(CommitGraphPanel.WIDTH, Integer.MAX_VALUE);
        final Dimension wrappedSize = description.getPreferredSize();
        description.setPreferredSize(wrappedSize);
        description.setMaximumSize(wrappedSize);

        add(authorLabel);
        add(description);
        add(dateLabel);
    }
}
