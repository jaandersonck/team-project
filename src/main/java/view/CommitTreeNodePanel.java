package view;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Panel that displays commit data
 */
public class CommitTreeNodePanel extends JPanel {
    private final JTextArea messageArea;

    public CommitTreeNodePanel(String author, String message, String date, int messageColumns) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        //Text must be monospaced for correct formatting
        final Font font = new Font(Font.MONOSPACED, Font.PLAIN, 12);
        final JTextArea messageArea = new JTextArea(message, 0, messageColumns);
        messageArea.setFont(font);
        messageArea.setEditable(false);
        messageArea.setOpaque(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        // Measure the wrapped height after giving the text area its column width.
        messageArea.setSize(messageArea.getPreferredSize().width, 1);
        final Dimension messageSize = messageArea.getPreferredSize();
        messageArea.setPreferredSize(messageSize);
        messageArea.setMaximumSize(messageSize);

        JComponent[] fields = {
            new JLabel(author),
            messageArea,
            new JLabel(date)
        };
        for (JComponent field : fields) {
            field.setFont(font);
            field.setAlignmentX(LEFT_ALIGNMENT);
            add(field);
        }
        setAlignmentY(TOP_ALIGNMENT);
        setMaximumSize(getPreferredSize());
    }
}
