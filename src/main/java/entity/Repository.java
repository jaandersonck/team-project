package entity;

public class Repository {

    private final String name;
    private final User owner;

    public Repository(String name, User owner){
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Repository name cannot be empty");
        }
        if (owner == null || owner.getUsername() == null || owner.getUsername().isBlank()) {
            throw new IllegalArgumentException("Owner cannot be empty");
        }
        this.name = name;
        this.owner = owner;
    }
    public String getName() { return name; }

    public User getOwner() { return owner; }

    /**
     * The raw repository with no edits
     */
    private CommitTree gitTreePure;
    /**
     * The repository as visible to the user, may be8 edited to fulfill certain use cases such as date restrictions
     */
    private CommitTree viewingTree;
}
