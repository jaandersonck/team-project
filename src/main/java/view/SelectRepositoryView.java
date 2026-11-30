package view;

import interface_adapter.login.LoginState;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.select_repository.SelectRepositoryController;
import interface_adapter.select_repository.SelectRepositoryState;
import interface_adapter.select_repository.SelectRepositoryViewModel;

import interface_adapter.select_repository.SelectRepositoryViewModelListener;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * View when the user logs into the system
 */

public class SelectRepositoryView extends JPanel implements ActionListener, SelectRepositoryViewModelListener {

    private final SelectRepositoryViewModel selectRepositoryViewModel;
    private final JPanel repositoryListPanel = new JPanel();
    private final List<JButton> buttons = new ArrayList<>();
    private SelectRepositoryController selectRepositoryController;
    private final JLabel title = new JLabel("Select Repository");
    private SearchRepositoryController searchRepositoryController;
    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = new JButton("Search");

    public SelectRepositoryView(SelectRepositoryViewModel selectRepositoryViewModel) {

        this.selectRepositoryViewModel = selectRepositoryViewModel;
        this.selectRepositoryViewModel.addListener(this);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(title);

        final JPanel searchPanel = new JPanel();

        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        searchButton.addActionListener(this);

        this.add(searchPanel);

        repositoryListPanel.setLayout(new BoxLayout(repositoryListPanel, BoxLayout.Y_AXIS));
        this.add(repositoryListPanel);


        // Populate the search results with the User's repositories, defined that that's what an empty search term does
        // for the search case
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (searchRepositoryController != null) {
                    searchRepositoryController.execute("");
                }
            }
        });
    }

    @Override // TODO : Logout button
    public void actionPerformed(ActionEvent ev) {
        if (ev.getSource() == searchButton && searchRepositoryController != null) {
            final String searchTerm = searchField.getText();
            searchRepositoryController.execute(searchTerm);
        }
    }

    @Override
    public void stateChanged(){
        final String username = selectRepositoryViewModel.getState().getUsername();
        if (username != null && !username.isBlank()){
            title.setText("Select Repository - " + username);
        }
        buildRepositoryButtons();
        repositoryListPanel.revalidate();
        repositoryListPanel.repaint();
    }

    public void buildRepositoryButtons(){
        // refresh the list panel and the buttons so the old ones do not remain
        repositoryListPanel.removeAll();
        buttons.clear();

        // assigns the names to the buttons
        List<String> repositories = selectRepositoryViewModel.getState().getRepositories();
        for (String repoURL : repositories){
            final JButton button = new JButton(repoURL);
            button.setAlignmentX(Component.CENTER_ALIGNMENT);

        // makes each button an action listener that calls the execute method whenever its clicked
            button.addActionListener(
                    new ActionListener(){
                        public void actionPerformed(ActionEvent evt){
                            if (evt.getSource().equals(button) && selectRepositoryController != null){
                                selectRepositoryController.execute(repoURL);
                            }
                        }
                    });
            buttons.add(button);
            repositoryListPanel.add(button);
        }
    }

    public void setSelectRepositoryController(SelectRepositoryController controller){
            this.selectRepositoryController = controller;
    }

    public void setSearchRepositoryController(SearchRepositoryController controller) {
        this.searchRepositoryController = controller;
    }
}
