package entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import java.util.LinkedHashMap;
import java.util.List;
import entity.Commit;
import java.util.Date;
import java.util.HashSet;
import java.util.ArrayList;

public class CommitTreeTest {
    
    private static CommitTree genTreeNode(String branchName, String commitSHA) {
        return new CommitTree(branchName, new Commit(commitSHA, new ArrayList<String>(), null, null, null));
    }

    private static CommitTree genTestTree() {
    CommitTree tree = genTreeNode("A", "A1");
        tree.setNextCommit(genTreeNode("A", "A2"));
        tree.getNextCommit().setNextCommit(genTreeNode("A", "A3"));
        tree.addBranch(genTreeNode("B", "B1"));
        tree.getBranches().get(0).setNextCommit(genTreeNode("B", "B2"));
        tree.addBranch(genTreeNode("C", "C1"));
        tree.getBranches().get(1).addBranch(genTreeNode("D", "D1"));
        return tree;
    }

    //Actual tests follow from here
    @Test 
    public void testSearch() {
        CommitTree tree = genTestTree();
        assert(tree.findNodeByCommit("B2") != null);
        assert(tree.getBranches().get(0).getNextCommit() == tree.findNodeByCommit("B2"));
        assert(tree.findNodeByCommit("wasd") == null);

        Commit c = genTreeNode("B", "B2").getCommit();
        assert(tree.getBranches().get(0).getNextCommit() == tree.findNodeByCommit(c));
        Commit c2 = genTreeNode("null", "null").getCommit();
        assert(tree.findNodeByCommit(c2) == null);
    }

    @Test 
    public void testTreeBranchCount() {
        CommitTree tree = genTestTree();
        assert(tree.findBranches().size() == 4);
    }

    @Test 
    public void testTreeDepthCount() {
        CommitTree tree = genTestTree();
        System.out.println(tree.findDepth());
        assert(tree.findDepth() == 3);
    }
}
