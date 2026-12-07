package entity;

import org.junit.jupiter.api.Test;

import auxillary_test_classes.TestDataCreator;

public class CommitTreeTest {

    //Actual tests follow from here
    @Test
    public void testSearch() {
        CommitTree tree = TestDataCreator.genTestTree();
        assert (tree.findNodeByCommit("B2") != null);
        assert (tree.getBranches().get(0).getNextCommit() == tree.findNodeByCommit("B2"));
        assert (tree.findNodeByCommit("wasd") == null);

        Commit c = TestDataCreator.genTreeNode("B", "B2").getCommit();
        assert (tree.getBranches().get(0).getNextCommit() == tree.findNodeByCommit(c));
        Commit c2 = TestDataCreator.genTreeNode("null", "null").getCommit();
        assert (tree.findNodeByCommit(c2) == null);
    }

    @Test
    public void testTreeBranchCount() {
        CommitTree tree = TestDataCreator.genTestTree();
        assert (tree.findAllBranches().size() == 4);
    }

    @Test
    public void testTreeDepthCount() {
        CommitTree tree = TestDataCreator.genTestTree();
        assert (tree.findDepth() == 3);
    }
}
