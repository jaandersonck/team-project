package interface_adapter.repo_viewer;

import java.util.Date;
import java.util.List;

public class CommitInfo {
    public final String author;
    public final String message;
    public final Date date;
    public final String sha;
    public final List<String> parentShas;
    public final String branchName;

    public CommitInfo(String author, String message, Date date) {
        this(author, message, date, null, List.of());
    }

    public CommitInfo(String author, String message, Date date, String sha, List<String> parentShas) {
        this(author, message, date, sha, parentShas, null);
    }

    public CommitInfo(String author, String message, Date date,
                      String sha, List<String> parentShas, String branchName) {
        this.author = author;
        this.message = message;
        this.date = date;
        this.sha = sha;
        this.parentShas = parentShas;
        this.branchName = branchName;
    }
}
