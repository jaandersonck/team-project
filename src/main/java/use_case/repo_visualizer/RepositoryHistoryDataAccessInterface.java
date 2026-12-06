package use_case.repo_visualizer;

import java.text.ParseException;
import java.util.List;
import entity.CommitTree;
import entity.Repository;
import use_case.DataAccessException;

public interface RepositoryHistoryDataAccessInterface {
    Repository getCurrentRepository();
    List<String> getBranchesFromGithub(Repository repository) throws DataAccessException;
    CommitTree fetchRepositoryTree(Repository repository) throws DataAccessException, ParseException;
    CommitTree fetchBranchHistory(Repository repository, String branch) throws DataAccessException;
}
