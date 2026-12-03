package viewing;

import javax.swing.JFrame;

import org.junit.jupiter.api.Test;

import auxillary_test_classes.TestDataCreator;
import entity.CommitTree;
import interface_adapter.repo_viewer.CommitInfo;
import interface_adapter.repo_viewer.RepoViewModel;
import interface_adapter.repo_viewer.RepoViewState;
import interface_adapter.repo_viewer.RepoVisualizerOutputBoundary;
import use_case.repo_visualizer.RepoVisualizerDataAccessInterface;
import use_case.repo_visualizer.RepoVisualizerInteractor;
import use_case.repo_visualizer.RepoVisualizerOutputData;
import use_case.repo_visualizer.RepoVisualizerOutputDatum;
import view.RepoView;

public class RepoViewTest {
    private static CommitInfo[][] info;
    @Test 
    public void testOutput() {
        //begin by filling info
        RepoVisualizerInteractor interactor = new RepoVisualizerInteractor(new RepoVisualizerOutputBoundary() {
        @Override 
        public void prepareView(RepoVisualizerOutputData data) {
            info = new CommitInfo[data.panels.length][data.panels[0].length];
            for(int y = 0; y < data.panels.length; y++)
                for(int x = 0; x < data.panels[y].length; x++) {
                    RepoVisualizerOutputDatum datum = data.panels[y][x];
                    info[y][x] = new CommitInfo(datum.author, datum.message, datum.date);
                }
        }}, new RepoVisualizerDataAccessInterface() {
            @Override
            public CommitTree getViewingTree() {
                return TestDataCreator.genTestTree();
            }   
        });
        interactor.execute();
        //end filling info
        
        RepoViewModel model = new RepoViewModel();
        model.setState(new RepoViewState(info));
        RepoView view = new RepoView(model);
        view.setVisible(true);
        view.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        while(view.isDisplayable()){} //loop prevents test from ending until panel is closed
    }
    @SuppressWarnings("unused")
    @Test 
    public void doesNotBreakWithDefaultViewModel() {
        RepoView view = new RepoView(new RepoViewModel());
    }
}
