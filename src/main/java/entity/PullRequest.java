package entity;

import java.time.LocalDate;

/**
 * Internally held representation of a pull request on a git repo.
 */
public class PullRequest {
    private String title;
    private int number;
    private String user;
    private String body;
    private LocalDate createdAt;
    private boolean draft;

    /**
     * Returns the pull request's title.
     * @return the title, or null if it hasn't been set yet
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the pull request's title.
     * @param title the title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the pull request's number, as shown on GitHub.
     * @return the pull request number
     */
    public int getNumber() {
        return number;
    }

    /**
     * Sets the pull request's number.
     * @param number the pull request number
     */
    public void setNumber(int number) {
        this.number = number;
    }

    /**
     * Returns the username of the user who opened the pull request.
     * @return the username, or null if it hasn't been set yet
     */
    public String getUser() {
        return user;
    }

    /**
     * Sets the username of the user who opened the pull request.
     * @param user the username
     */
    public void setUser(String user) {
        this.user = user;
    }

    /**
     * Returns the pull request's description.
     * @return the body, or null if it hasn't been set yet
     */
    public String getBody() {
        return body;
    }

    /**
     * Sets the pull request's description.
     * @param body the body
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Returns the date on which the pull request was created.
     * @return the creation date, or null if it hasn't been set yet
     */
    public LocalDate getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the pull request's creation date.
     * @param createdAt the creation date
     */
    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns whether the pull request is a draft.
     * @return true if the pull request is a draft, false otherwise
     */
    public boolean isDraft() {
        return draft;
    }

    /**
     * Sets the pull request's draft status.
     * @param draft whether the pull request is a draft
     */
    public void setDraft(boolean draft) {
        this.draft = draft;
    }
}
