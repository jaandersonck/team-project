package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/** One entry in the selected branch's commit history. */
public class CommitTreeNodePanel extends JPanel {

    public CommitTreeNodePanel(String author, String message, String date) {
        super(new BorderLayout(0, 6));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        final JLabel authorLabel = new JLabel(author);
        authorLabel.setFont(authorLabel.getFont().deriveFont(Font.BOLD));
        final JPanel metadata = new JPanel(new BorderLayout(12, 0));
        metadata.add(authorLabel, BorderLayout.WEST);
        metadata.add(new JLabel(date), BorderLayout.EAST);
        add(metadata, BorderLayout.NORTH);

        final JTextArea body = new JTextArea(message);
        body.setFont(authorLabel.getFont().deriveFont(Font.PLAIN));
        body.setOpaque(false);
        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
