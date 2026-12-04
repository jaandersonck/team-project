package view;

import java.awt.Color;
import java.awt.event.ActionEvent;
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
        setBorder(BorderFactory.createLineBorder(Color.black));
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        formerField = new JTextField(10); //length of DD/MM/YYYY
        latterField = new JTextField(10);
        formerField.addActionListener(new ActionListener() {
            @Override 
            public void actionPerformed(ActionEvent event) {
                String textField = formerField.getText();
                if (!textField.equals(formerDate))
                    controller.execute(textField, latterDate);
                formerDate = textField;
            }
        });
        latterField.addActionListener(new ActionListener() {
            @Override 
            public void actionPerformed(ActionEvent event) {
                String textField = latterField.getText();
                if (!textField.equals(latterDate))
                    controller.execute(formerDate, textField);
                latterDate = textField;
            }
        });

        add(formerField);
        add(new JLabel("   ")); //Adds a small amount of space between entries
        add(latterField);
        appendedTo.appendView(this);
    }
}
