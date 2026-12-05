package app;

import javax.swing.*;

public class Main {
    /**
     * Builds and launches the application.
     * @param args unused command line arguments
     */
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addSelectRepositoryView()
                .addPullRequestsView()
                .addSearchRepositoryUseCase()
                .addSelectRepositoryUseCase()
                .addRepositoryViewUseCase()
                .addRepositoryDateFilterUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addPullRequestUseCase()
                .addRestoreSessionUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
