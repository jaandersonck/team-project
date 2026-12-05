package interface_adapter.repo_viewer;

import java.util.Date;
import java.util.List;

public class CommitInfo {
    public final String author;
    public final String message;
    public final Date date;
    public final String sha;
    public final List<String> parentShas;
    public final String branch;

    public CommitInfo(String author, String message, Date date) {
        this(author, message, date, null, List.of(), null);
    }

    public CommitInfo(String author, String message, Date date,
            String sha, List<String> parentShas, String branch) {
        this.sha = sha;
        this.parentShas = parentShas;
        this.branch = branch;
        this.author = author;
        this.message = message;
        this.date = date;
    }
}
