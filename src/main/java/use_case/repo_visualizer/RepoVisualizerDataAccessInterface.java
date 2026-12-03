package use_case.repo_visualizer;

import entity.CommitTree;

/**
 * Implementing class must be able to provide a CommitTree for viewing
 */
public interface RepoVisualizerDataAccessInterface {
    /**
     * Gets the tree to be displayed via GUI
     * @return the tree to be viewed
    */
    CommitTree getViewingTree();
}
