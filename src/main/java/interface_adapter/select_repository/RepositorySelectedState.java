package interface_adapter.select_repository;

public class RepositorySelectedState {

    private String repository = "";

    public RepositorySelectedState(RepositorySelectedState copy) {
        repository = copy.repository;
    }

    public RepositorySelectedState() {

    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }


}
