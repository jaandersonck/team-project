package use_case.repo_date_filter;

import java.util.Date;
import java.util.List;

import entity.CommitTree;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;
import use_case.repo_visualizer.RepoVisualizerDataAccessInterface;
import use_case.repo_visualizer.RepoVisualizerIntermediaryOutputData;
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
        formerDate = parseStringToDate(former);
        latterDate = parseStringToDate(latter);        
        CommitTree viewing = data.getViewingTree();
        //Depth defines the "height" of the repo (ie how many commits deep the furthest branch goes)
        //the number of branches defines the "width," each branch needs a separate column, 1 is added to account for the empty node
        int width = viewing.findAllBranches().size();
        int depth = viewing.findDepth() + 1;
        RepoVisualizerIntermediaryOutputData output = new RepoVisualizerIntermediaryOutputData(depth, width);
        executeHelper(0, 0, viewing, output);
        RepoVisualizerOutputData out = new RepoVisualizerOutputData(output);
        presenter.prepareView(out);
    }
    //largely pulled from the repo visualizer interactor
    private void executeHelper(int xPos, int yPos, CommitTree viewingTree, RepoVisualizerIntermediaryOutputData outputData) {
        while(viewingTree != null) {
            Date commitDate = viewingTree.getCommit().date;
            boolean inDateRange = true;
            if(formerDate != null)
                if(formerDate.compareTo(commitDate) == 1) //if the minimum date is larger than the commit's date
                    inDateRange = false;
            if(latterDate != null)
                if(latterDate.compareTo(commitDate) == -1) //if the maximum date is smaller than the commit's date
                    inDateRange = false;
            if(inDateRange)
                outputData.graph[yPos][xPos] = viewingTree;
            List<CommitTree> branches = viewingTree.getBranches();
            int offset = xPos + 1; //offset for branches
            for(int i = 0; i < branches.size(); i++) {
                //Swap to yPos+1 to to move branches to the row below, currently branches are arranged laterally
                executeHelper(offset, yPos, branches.get(i), outputData);   
                offset += branches.get(i).findAllBranches().size();
            }
            viewingTree = viewingTree.getNextCommit();
            yPos++;
        }
    }
    private Date parseStringToDate(String parsed) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
            LocalDate date = LocalDate.parse(parsed, formatter);
            Date finalDate = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant()); //parses given date to a date object
            return finalDate;
        } 
        catch(DateTimeParseException e) {
            return null; //The user has incorrectly entered a date, do not filter
        }
    }
}
