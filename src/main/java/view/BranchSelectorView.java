package view;

import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

class BranchSelectorView extends JPanel {
    static final String ALL_BRANCHES = "All branches";

    private final JComboBox<String> branches = new JComboBox<>();
    private boolean updatingBranches;

    BranchSelectorView() {
        super(new FlowLayout(FlowLayout.LEADING));
        final JLabel branchLabel = new JLabel("Branch");
        branchLabel.setLabelFor(branches);
        branches.setPrototypeDisplayValue("feature/repository-overview");
        branches.setEnabled(false);
        add(branchLabel);
        add(branches);
        add(new JLabel("Up to 100 commits per branch"));
    }

    public void setBranches(List<String> names, String selected) {
        updatingBranches = true;
        branches.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
        branches.setSelectedItem(selected);
        branches.setEnabled(!names.isEmpty());
        updatingBranches = false;
    }

    public void onBranchSelected(Consumer<String> listener) {
        branches.addActionListener(event -> {
            final String selected = (String) branches.getSelectedItem();
            if (!updatingBranches && selected != null) {
                listener.accept(selected);
            }
        });
    }
}
