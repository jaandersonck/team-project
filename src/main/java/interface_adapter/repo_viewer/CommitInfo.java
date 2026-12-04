package interface_adapter.repo_viewer;

import java.util.Date;

public class CommitInfo {
    public final String author;
    public final String message;
    public final Date date;
    public CommitInfo(String author, String message, Date date) {
        this.author = author;
        this.message = message;
        this.date = date;
    }
}
