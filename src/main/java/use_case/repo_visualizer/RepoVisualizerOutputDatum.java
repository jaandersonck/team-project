package use_case.repo_visualizer;

import java.util.Date;

/**
 * Carries commit info to the presenter
 */
public class RepoVisualizerOutputDatum {
    public final String author; 
    public final String message;
    public final Date date;
    public RepoVisualizerOutputDatum(String author, String message, Date date) {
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
