package interface_adapter.select_repository;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.ViewState;

public class RepositorySelectedViewModel {

    private final List<RepositorySelectedViewModelListener> listeners = new ArrayList<>();

    public static final ViewState VIEW_NAME = ViewState.VIEW_REPOSITORY;

    private RepositorySelectedState state = new RepositorySelectedState();

    public RepositorySelectedState getState() {
        return this.state;
    }

    public void setState(RepositorySelectedState state) {
        this.state = state;
    }

    public void addListener(RepositorySelectedViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (RepositorySelectedViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
