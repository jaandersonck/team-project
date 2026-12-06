package view;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import interface_adapter.repo_date_filter.RepoDateFilterController;
import interface_adapter.repo_viewer.RepoViewModel;

public class RepoDateFilterView extends JPanel {
    private RepoDateFilterController controller;
    private String formerDate;
    private String latterDate;
    private JTextField formerField;
    private JTextField latterField;
    /**
     * Constructs the view by which can be used to filter the date displayed by repo view through model modification
     * @param model The viewmodel used by the repo view
     * @param appendedTo The panel to append this to
     */
    public RepoDateFilterView(RepoViewModel model, RepoDateFilterController controllerGiven, AppendableView appendedTo) {
        controller = controllerGiven;
        setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.black),
                "Filter commits by date (DD/MM/YYYY). Press Enter in either field to apply."));
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        formerField = new JTextField(10); //length of DD/MM/YYYY
        latterField = new JTextField(10);
        formerField.setMaximumSize(formerField.getPreferredSize());
        latterField.setMaximumSize(latterField.getPreferredSize());
        formerField.addActionListener(new ActionListener() {
            @Override 
            public void actionPerformed(ActionEvent event) {
                String textField = formerField.getText();
                if (!textField.equals(formerDate) || !latterField.getText().equals(latterDate)) {
                    latterDate = latterField.getText();
                    controller.execute(textField, latterDate);
                }
                formerDate = textField;
            }
        });
        latterField.addActionListener(new ActionListener() {
            @Override 
            public void actionPerformed(ActionEvent event) {
                String textField = latterField.getText();
                if (!textField.equals(latterDate) || !formerField.getText().equals(formerDate)) {
                    formerDate = formerField.getText();
                    controller.execute(formerDate, textField);
                }
                latterDate = textField;
            }
        });

        JLabel start = new JLabel("Start date");
        start.setLabelFor(formerField);
        add(start);
        add(formerField);
        add(new JLabel("   ")); //Adds a small amount of space between entries
        JLabel end = new JLabel("End date");
        end.setLabelFor(latterField);
        add(end);
        add(latterField);
        add(Box.createHorizontalGlue());
        appendedTo.appendView(this);
    }

    public void applyRange() {
        formerDate = formerField.getText();
        latterDate = latterField.getText();
        controller.execute(formerDate, latterDate);
    }

    public void reset() {
        formerField.setText("");
        latterField.setText("");
        formerDate = null;
        latterDate = null;
    }
}
