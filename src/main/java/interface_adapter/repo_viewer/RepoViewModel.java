package interface_adapter.repo_viewer;

import java.util.ArrayList;

import interface_adapter.ViewState;

public class RepoViewModel {
    public static final ViewState VIEW_STATE = ViewState.VIEW_REPOSITORY;
    private RepoViewState state;
    private ArrayList<RepoViewModelListener> listeners = new ArrayList<RepoViewModelListener>();
    /**
     * Changes states, if a new state is provided, updates all listeners
     * @param state the state to update this object with
     */
    public void setState(RepoViewState state) {
        if (state != this.state) {
            this.state = state;
            updateListeners();
        }
    }
    public RepoViewState getState() {
        return state;
    }
    /**
     * Adds a listener
     * @param listener the listener to be added
     */
    public void addListener(RepoViewModelListener listener) {
        listeners.add(listener);
    }
    private void updateListeners() {
        for (RepoViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
