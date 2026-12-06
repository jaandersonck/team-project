package view;

import java.awt.Component;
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
        this(author, message, date, messageColumns, 12);
    }

    CommitTreeNodePanel(String author, String message, String date, int messageColumns, int fontSize) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        messageArea = new JTextArea(message, 0, messageColumns);
        messageArea.setEditable(false);
        messageArea.setOpaque(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        JComponent[] fields = {
            new JLabel(author),
            messageArea,
            new JLabel(date)
        };
        for (JComponent field : fields) {
            field.setAlignmentX(LEFT_ALIGNMENT);
            add(field);
        }
        setAlignmentY(TOP_ALIGNMENT);
        setCommitFontSize(fontSize);
    }

    void setCommitFontSize(int fontSize) {
        // Keep the message wrapping and column padding in the same monospaced font.
        final Font font = new Font(Font.MONOSPACED, Font.PLAIN, fontSize);
        for (Component field : getComponents()) {
            field.setFont(font);
        }

        messageArea.setPreferredSize(null);
        final Insets insets = messageArea.getInsets();
        final int messageWidth = messageArea.getFontMetrics(font).charWidth('m') * messageArea.getColumns()
                + insets.left + insets.right;
        messageArea.setSize(messageWidth, 1);
        final Dimension messageSize = messageArea.getPreferredSize();
        messageArea.setPreferredSize(messageSize);
        messageArea.setMaximumSize(messageSize);
        invalidate();
        setMaximumSize(getPreferredSize());
    }
}
