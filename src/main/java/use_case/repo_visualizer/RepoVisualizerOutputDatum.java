package use_case.repo_visualizer;

import java.util.Date;
import java.util.List;

/**
 * Carries commit info to the presenter
 */
public class RepoVisualizerOutputDatum {
    public final String author; 
    public final String message;
    public final Date date;
    public final String sha;
    public final List<String> parentShas;
    public final String branch;

    public RepoVisualizerOutputDatum(String author, String message, Date date) {
        this(author, message, date, null, List.of(), null);
    }

    public RepoVisualizerOutputDatum(String author, String message, Date date,
            String sha, List<String> parentShas, String branch) {
        this.sha = sha;
        this.parentShas = parentShas;
        this.branch = branch;
        this.author = author;
        this.message = message;
        this.date = date;
    }
    public static RepoVisualizerOutputDatum nullDatum() {
        return new RepoVisualizerOutputDatum("", "", null);
    }
    public boolean isNull() {
        return author == "" && message == "" && date == null;
    }
}
