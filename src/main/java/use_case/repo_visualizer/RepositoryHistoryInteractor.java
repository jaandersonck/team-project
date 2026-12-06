package use_case.repo_visualizer;

import java.text.ParseException;
import java.util.List;
import entity.CommitTree;
import entity.Repository;
import use_case.DataAccessException;

public class RepositoryHistoryInteractor {
    private final RepositoryHistoryDataAccessInterface data;

    public RepositoryHistoryInteractor(RepositoryHistoryDataAccessInterface data) {
        this.data = data;
    }

    public Repository currentRepository() {
        return data.getCurrentRepository();
    }

    public List<String> branches(Repository repository) throws DataAccessException {
        return data.getBranchesFromGithub(repository);
    }

    public CommitTree history(Repository repository, String branch) throws DataAccessException, ParseException {
        if (branch == null) {
            return data.fetchRepositoryTree(repository);
        }
        return data.fetchBranchHistory(repository, branch);
    }

    public void selectHistory(Repository repository, CommitTree tree) {
        repository.setViewingTree(tree);
    }
}
