package use_case.display;

import entity.CommitTree;

public interface DisplayDataAccessInterface {
    /**
     * Gets the tree to be displayed via GUI
     * @return the tree to be viewed
    */
    CommitTree getViewingTree();
}