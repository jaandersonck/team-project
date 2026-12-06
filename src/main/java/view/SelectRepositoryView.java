package view;

import interface_adapter.login.LoginState;
import interface_adapter.logout.LogoutController;
import interface_adapter.search_repository.SearchRepositoryController;
import interface_adapter.select_repository.SelectRepositoryController;
import interface_adapter.select_repository.SelectRepositoryState;
import interface_adapter.select_repository.SelectRepositoryViewModel;

import interface_adapter.select_repository.SelectRepositoryViewModelListener;
import javax.swing.*;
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
    private SelectRepositoryController selectRepositoryController;

    private final JPanel repositoryListPanel = new JPanel();
    private final JScrollPane repositoryScroll = new JScrollPane(repositoryListPanel);
    private final JLabel repositoryErrorField = new JLabel();
    private final List<JButton> buttons = new ArrayList<>();
    private final JLabel title = new JLabel("Select Repository");

    private SearchRepositoryController searchRepositoryController;
    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = new JButton("Search");
    private LogoutController logoutController;
    private final JButton logoutButton = new JButton("Logout");

    public SelectRepositoryView(SelectRepositoryViewModel selectRepositoryViewModel) {

        this.selectRepositoryViewModel = selectRepositoryViewModel;
        this.selectRepositoryViewModel.addListener(this);

        setLayout(new BorderLayout());
        final JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        final JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutButton.addActionListener(this);
        logoutPanel.add(logoutButton);
        header.add(logoutPanel);

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(title);
        header.add(repositoryErrorField);

        final JPanel searchPanel = new JPanel();

        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        searchButton.addActionListener(this);
        searchField.addActionListener(event -> searchButton.doClick(0));

        header.add(searchPanel);

        repositoryListPanel.setLayout(new BoxLayout(repositoryListPanel, BoxLayout.Y_AXIS));
        repositoryScroll.setPreferredSize(new Dimension(480, 320));
        repositoryScroll.getVerticalScrollBar().setUnitIncrement(20);
        add(header, BorderLayout.NORTH);
        add(repositoryScroll, BorderLayout.CENTER);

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

    /**
     * actionPerformed will call the controllers when the relevant button is clicked
     * @param ev the event to be processed
     */
    @Override
    public void actionPerformed(ActionEvent ev) {
        if (ev.getSource() == searchButton) {
            final String searchTerm = searchField.getText();
            searchRepositoryController.execute(searchTerm);
        } else if (ev.getSource() == logoutButton && logoutController != null){
            logoutController.execute();
        }
    }

    /**
     * once the state is changed, the view will dynamically create the list of buttons with repo names and set the text
     * of the repository error field
     */
    @Override
    public void stateChanged(){
        final String username = selectRepositoryViewModel.getState().getUsername();
        if (username != null && !username.isBlank()){
            title.setText("Select Repository - " + username);
        }
        buildRepositoryButtons();
        repositoryScroll.getViewport().setViewPosition(new Point(0, 0));
        repositoryListPanel.revalidate();
        repositoryListPanel.repaint();

        repositoryErrorField.setText(selectRepositoryViewModel.getState().getRepositoryError());
    }

    /**
     * the method that creates the buttons and assigns the name of the repositories to each one of them
     */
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

    /**
     * sets the controller
     * @param controller controller of the Select repo
     */
    public void setSelectRepositoryController(SelectRepositoryController controller){
            this.selectRepositoryController = controller;
    }

    /**
     * sets the controller
     * @param controller controller of the search repo
     */
    public void setSearchRepositoryController(SearchRepositoryController controller) {
        this.searchRepositoryController = controller;
    }

    /**
     * sets the controller
     * @param controller controller of the logout
     */
    public void setLogoutController(LogoutController controller){
        this.logoutController = controller;
    }
}
