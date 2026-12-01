package interface_adapter.select_repository;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for Select Repository
 */

public class SelectRepositoryViewModel {

    private final List<SelectRepositoryViewModelListener> listeners = new ArrayList<>();

    public static final String SELECT_REPOSITORY = "select repository";

    private SelectRepositoryState state = new SelectRepositoryState();

    /**
     * @return the state of the select repository
     */
    public SelectRepositoryState getState(){ return this.state; }

    /**
     * set the state when the state is changed
     * @param state is the changed state
     */
    public void setState(SelectRepositoryState state){ this.state = state; }

    /**
     * adds the listener to the above list of RepositoryViewModelListener
     * @param listener is the listener
     */
    public void addListener(SelectRepositoryViewModelListener listener){ listeners.add(listener); }

    /**
     * notifies any change in the state of the select repository
     */
    public void notifyStateChanged(){
        for (SelectRepositoryViewModelListener listener : listeners){
            listener.stateChanged();
        }
    }
}
