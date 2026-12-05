package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import interface_adapter.repo_date_filter.RepoDateFilterController;
import interface_adapter.repo_viewer.RepoViewModel;

public class RepoDateFilterView extends JPanel {
    private final JTextField startField = new JTextField(10);
    private final JTextField endField = new JTextField(10);
    private final RepoDateFilterController controller;

    public RepoDateFilterView(
            RepoViewModel model,
            RepoDateFilterController controller,
            AppendableView appendedTo) {

        super(new BorderLayout());
        this.controller = controller;
        setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 12));
        final String instructions =
                "Filter commits by date (DD/MM/YYYY). Press Enter in either field to apply.";
        add(new JLabel(instructions), BorderLayout.NORTH);

        final JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEADING, 5, 4));
        final JLabel startLabel = new JLabel("Start date");
        final JLabel endLabel = new JLabel("End date");
        startLabel.setLabelFor(startField);
        endLabel.setLabelFor(endField);
        fields.add(startLabel);
        fields.add(startField);
        fields.add(endLabel);
        fields.add(endField);
        add(fields, BorderLayout.CENTER);

        final ActionListener apply = event -> applyRange();
        startField.addActionListener(apply);
        endField.addActionListener(apply);
        appendedTo.appendView(this);
    }

    public void applyRange() {
        controller.execute(startField.getText(), endField.getText());
    }

    public void reset() {
        startField.setText("");
        endField.setText("");
    }
}
