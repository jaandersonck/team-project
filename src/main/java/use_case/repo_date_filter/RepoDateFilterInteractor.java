package use_case.repo_date_filter;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;
import use_case.repo_visualizer.RepoVisualizerInteractor;
import use_case.repo_visualizer.RepoVisualizerDataAccessInterface;

public class RepoDateFilterInteractor implements RepoDateFilterInputBoundary {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final RepoVisualizerInteractor visualizer;

    public RepoDateFilterInteractor(RepoVisualizerDataAccessInterface data, RepoVisualizerOutputBoundary presenter) {
        visualizer = new RepoVisualizerInteractor(presenter, data);
    }

    public void execute(String former, String latter) {
        LocalDate start = parse(former);
        LocalDate end = parse(latter);
        visualizer.execute(commit -> {
            if (commit.date == null) {
                return start == null && end == null;
            }
            LocalDate date = commit.date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            return (start == null || !date.isBefore(start)) && (end == null || !date.isAfter(end));
        });
    }

    private LocalDate parse(String value) {
        try {
            return value == null || value.isBlank() ? null : LocalDate.parse(value.trim(), FORMAT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
