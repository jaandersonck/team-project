package view;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import interface_adapter.repo_date_filter.RepoDateFilterController;
import interface_adapter.repo_viewer.RepoViewModel;

public class RepoDateFilterView extends JPanel {
    private RepoDateFilterController controller;
    private JTextField formerField;
    private JTextField latterField;
    /**
     * Constructs the view by which can be used to filter the date displayed by repo view through model modification
     * @param model The viewmodel used by the repo view
     * @param appendedTo The panel to append this to
     */
    public RepoDateFilterView(RepoViewModel model, RepoDateFilterController controllerGiven, AppendableView appendedTo) {
        controller = controllerGiven;
        setBorder(BorderFactory.createLineBorder(Color.black));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        formerField = new JTextField(10); //length of DD/MM/YYYY
        latterField = new JTextField(10);
        final ActionListener apply = event -> applyRange();
        formerField.addActionListener(apply);
        latterField.addActionListener(apply);

        add(new JLabel("Filter commits by date (DD/MM/YYYY). Press Enter in either field to apply."));
        final JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEADING));
        final JLabel start = new JLabel("Start date");
        final JLabel end = new JLabel("End date");
        start.setLabelFor(formerField);
        end.setLabelFor(latterField);
        fields.add(start);
        fields.add(formerField);
        fields.add(end);
        fields.add(latterField);
        add(fields);
        appendedTo.appendView(this);
    }

    public void applyRange() {
        controller.execute(formerField.getText(), latterField.getText());
    }

    public void reset() {
        formerField.setText("");
        latterField.setText("");
    }
}
