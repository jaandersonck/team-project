package auxillary_test_classes;
import java.util.ArrayList;

import entity.Commit;
import entity.CommitTree;

/**
 * General purpose class for creating data for testing
 */
public class TestDataCreator {
    public static CommitTree genTreeNode(String branchName, String commitSHA) {
        //author and message are the commitSHA to provide redundancy should data be lost from transformation into later forms
        return new CommitTree(branchName, new Commit(commitSHA, new ArrayList<String>(), commitSHA, commitSHA, null));
    }

    public static CommitTree genTestTree() {
        CommitTree tree = genTreeNode("A", "A1");
        tree.setNextCommit(genTreeNode("A", "A2"));
        tree.getNextCommit().setNextCommit(genTreeNode("A", "A3"));
        tree.addBranch(genTreeNode("B", "B1"));
        tree.getBranches().get(0).setNextCommit(genTreeNode("B", "B2"));
        tree.addBranch(genTreeNode("C", "C1"));
        tree.getBranches().get(1).addBranch(genTreeNode("D", "D1"));
        return tree;
    }
}
