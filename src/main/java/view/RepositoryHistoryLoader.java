package view;

import entity.Repository;
import entity.CommitTree;
import use_case.repo_visualizer.RepositoryHistoryInteractor;

import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Runs history requests off the Swing event thread and displays only the current result. */
public class RepositoryHistoryLoader {
    private final RepositoryHistoryInteractor interactor;
    private final RepoView repositoryView;
    private final RepoDateFilterView repoDateFilterView;
    private final BranchSelectorView branchesView = new BranchSelectorView();
    private SwingWorker<?, ?> historyWorker;

    public RepositoryHistoryLoader(RepositoryHistoryInteractor interactor, RepoView view, RepoDateFilterView filter) {
        this.interactor = interactor;
        this.repositoryView = view;
        this.repoDateFilterView = filter;
        view.appendView(branchesView, true);
        branchesView.onBranchSelected(this::loadBranchHistory);
    }

    public void loadRepositoryBranches() {
        final Repository selected = interactor.currentRepository();
        repoDateFilterView.reset();
        repoDateFilterView.setVisible(false);
        branchesView.setBranches(List.of(), null);
        repositoryView.showMessage("Loading branches…");

        final Callable<List<String>> fetchBranches =
                () -> interactor.branches(selected);
        loadInBackground(selected, fetchBranches, branches -> {
            if (branches.isEmpty()) {
                repositoryView.showMessage("This repository has no branches.");
                return;
            }

            final List<String> choices = new ArrayList<>(branches);
            choices.add(0, BranchSelectorView.ALL_BRANCHES);
            final String preferred = branches.contains("main") ? "main" : selected.defaultBranch;
            final String initial = branches.contains(preferred) ? preferred : branches.get(0);
            branchesView.setBranches(choices, initial);
            loadBranchHistory(initial);
        });
    }

    public void loadBranchHistory(String branch) {
        final Repository selected = interactor.currentRepository();
        repoDateFilterView.setVisible(false);
        repositoryView.showMessage("Loading commits for " + branch + "…");

        final Callable<CommitTree> fetchHistory =
                () -> interactor.history(selected, BranchSelectorView.ALL_BRANCHES.equals(branch) ? null : branch);
        loadInBackground(selected, fetchHistory, tree -> {
            interactor.selectHistory(selected, tree);
            repoDateFilterView.applyRange();
            repoDateFilterView.setVisible(true);
        });
    }

    private <T> void loadInBackground(
            Repository repository,
            Callable<T> fetch,
            Consumer<T> display) {

        if (historyWorker != null) {
            historyWorker.cancel(true);
        }

        historyWorker = new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return fetch.call();
            }

            @Override
            protected void done() {
                final Repository currentRepository = interactor.currentRepository();
                if (this != historyWorker || isCancelled() || repository != currentRepository) {
                    return;
                }

                try {
                    display.accept(get());
                }
                catch (ExecutionException exception) {
                    repositoryView.showMessage(
                            "Could not load history: " + exception.getCause().getMessage());
                }
                catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    repositoryView.showMessage("Loading was interrupted.");
                }
            }
        };
        historyWorker.execute();
    }

}
