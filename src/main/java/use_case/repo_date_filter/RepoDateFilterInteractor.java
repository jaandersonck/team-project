package use_case.repo_date_filter;

import java.util.Date;
import java.util.List;

import entity.CommitTree;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import use_case.repo_visualizer.RepoVisualizerDataAccessInterface;
import use_case.repo_visualizer.RepoVisualizerIntermediaryOutputData;
import use_case.repo_visualizer.RepoVisualizerOutputBoundary;
import use_case.repo_visualizer.RepoVisualizerOutputData;

public class RepoDateFilterInteractor implements RepoDateFilterInputBoundary {
    private RepoVisualizerOutputBoundary presenter;
    private RepoVisualizerDataAccessInterface data;
    private Date formerDate;
    private Date latterDate;
    private static final String dateFormat = "dd/MM/yyyy";
    public RepoDateFilterInteractor(RepoVisualizerDataAccessInterface data, RepoVisualizerOutputBoundary presenter) {
        this.presenter = presenter;
        this.data = data;
    }
    @Override
    public void execute(String former, String latter) {
        formerDate = parseStringToDate(former, false);
        latterDate = parseStringToDate(latter, true);
        CommitTree viewing = data.getViewingTree();
        int width = viewing == null ? 0 : viewing.findWidth();
        int depth = viewing == null ? 0 : viewing.findDepth();
        RepoVisualizerIntermediaryOutputData output = new RepoVisualizerIntermediaryOutputData(depth, width);
        // The synthetic root sits outside the grid; its children start at (0, 0).
        int start = viewing != null && viewing.isFakeRoot() ? -1 : 0;
        executeHelper(start, start, viewing, output);
        RepoVisualizerOutputData out = new RepoVisualizerOutputData(output, viewing);
        presenter.prepareView(out);
    }
    //largely pulled from the repo visualizer interactor
    private void executeHelper(
            int xPos, int yPos, CommitTree viewingTree, RepoVisualizerIntermediaryOutputData outputData) {
        int offset = xPos + 1; // Reserve each side branch its own columns.
        while (viewingTree != null) {
            Date commitDate = viewingTree.isFakeRoot() ? null : viewingTree.getCommit().date;
            boolean inDateRange = true;
            if (formerDate != null) {
                if (commitDate == null || formerDate.after(commitDate)) {
                    inDateRange = false;
                }
            }
            if (latterDate != null) {
                if (commitDate == null || !commitDate.before(latterDate)) {
                    inDateRange = false;
                }
            }
            if (inDateRange && !viewingTree.isFakeRoot()) {
                outputData.graph[yPos][xPos] = viewingTree;
            }
            List<CommitTree> branches = viewingTree.getBranches();
            for (int i = 0; i < branches.size(); i++) {
                executeHelper(offset, yPos + 1, branches.get(i), outputData);
                offset += branches.get(i).findWidth();
            }
            viewingTree = viewingTree.getNextCommit();
            yPos++;
        }
    }
    private Date parseStringToDate(String parsed, boolean endDate) {
        if (parsed == null || parsed.isBlank()) {
            return null;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
            LocalDate date = LocalDate.parse(parsed.trim(), formatter);
            if (endDate) {
                date = date.plusDays(1); // Exclusive upper bound includes the entire end date.
            }
            Date finalDate = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            return finalDate;
        }
        catch (DateTimeParseException e) {
            return null; //The user has incorrectly entered a date, do not filter
        }
    }
}
