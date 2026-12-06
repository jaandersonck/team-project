package use_case.repo_visualizer;

import entity.Commit;
import entity.CommitTree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Recovers names for merged lanes from standard Git and GitHub merge subjects. */
final class MergedBranchNames {
    private static final Pattern PULL_REQUEST = Pattern.compile("^Merge pull request #\\d+ from [^/\\s]+/(\\S+)");
    private static final Pattern GIT_MERGE = Pattern.compile("^Merge (?:remote-tracking )?branch '([^']+)'");

    private MergedBranchNames() {
    }

    static Map<String, String> from(CommitTree root) {
        final Map<String, String> names = new HashMap<>();
        if (root == null) {
            return names;
        }

        final List<Commit> commits = new ArrayList<>();
        final Map<String, String> previousInLane = new HashMap<>();
        final Deque<CommitTree> remaining = new ArrayDeque<>();
        remaining.push(root);
        while (!remaining.isEmpty()) {
            final CommitTree node = remaining.pop();
            final CommitTree next = node.getNextCommit();
            remaining.addAll(node.getBranches());
            if (next != null) {
                remaining.push(next);
            }
            if (!node.isFakeRoot()) {
                final Commit commit = node.getCommit();
                commits.add(commit);
                if (node.getBranchName() != null && !node.getBranchName().isBlank()) {
                    names.put(commit.sha, node.getBranchName());
                }
                if (next != null) {
                    previousInLane.put(next.getCommit().sha, commit.sha);
                }
            }
        }

        for (Commit merge : commits) {
            if (merge.parentShas.size() == 2) {
                final String name = sourceName(merge.message);
                if (name != null) {
                    String sha = merge.parentShas.get(1);
                    while (sha != null && names.putIfAbsent(sha, name) == null) {
                        sha = previousInLane.get(sha);
                    }
                }
            }
        }
        return names;
    }

    private static String sourceName(String message) {
        final Matcher pullRequest = PULL_REQUEST.matcher(message);
        if (pullRequest.find()) {
            return pullRequest.group(1);
        }
        final Matcher gitMerge = GIT_MERGE.matcher(message);
        if (gitMerge.find()) {
            final String ref = gitMerge.group(1);
            if (message.startsWith("Merge remote-tracking branch")) {
                return ref.substring(ref.indexOf('/') + 1);
            }
            return ref;
        }
        return null;
    }
}
