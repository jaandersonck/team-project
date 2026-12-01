package use_case.repository_view;

import javax.swing.JLabel;

import org.junit.jupiter.api.Test;

import auxillary_test_classes.TestDataCreator;
import entity.CommitTree;
import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;
import use_case.repo_visualizer.RepoVisualizerDataAccessInterface;
import use_case.repo_visualizer.RepoVisualizerInteractor;
import use_case.repo_visualizer.RepoVisualizerOutputData;

public class RepoVisualizerInteractorTest {
    @Test 
    public void repoVisualizerInteractorTest() {
        RepoVisualizerInteractor interactor = new RepoVisualizerInteractor(new RepoVisualizerOutputBoundary() {
            @Override 
            public void prepareView(RepoVisualizerOutputData data) { 
                for(int i = 0; i < data.panels.length; i++) {
                    for(int x = 0; x < data.panels[i].length; x++)
                        if(data.panels[i][x] != null)
                            System.out.print(((JLabel)data.panels[i][x].getComponents()[0]).getText()); //pull out identifier from author
                    System.out.print("\n");
                }
            }
        });
        interactor.execute(new RepoVisualizerDataAccessInterface() {
            @Override
            public CommitTree getViewingTree() {
                return TestDataCreator.genTestTree();
            }   
        });
    }
}
