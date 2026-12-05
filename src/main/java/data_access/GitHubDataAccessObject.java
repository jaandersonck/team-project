package data_access;

import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;

import java.io.IOException;
import java.time.Instant;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.DateTimeException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.Commit;
import entity.CommitTree;
import entity.CommitTreeFactory;
import entity.Repository;
import entity.User;
import entity.UserFactory;
import entity.PullRequest;
import okhttp3.Response;
import use_case.DataAccessException;
import use_case.repo_visualizer.RepositoryHistoryDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.repo_visualizer.RepoVisualizerDataAccessInterface;
import use_case.logout.LogoutGithubDataAccessInterface;
import use_case.logout.LogoutRepositoryDataAccessInterface;
import use_case.search_repository.SearchRepositoryDataAccessInterface;
import use_case.search_repository.SearchRepositoryResult;
import use_case.select_repository.SelectRepositoryDataAccessInterface;
import use_case.restore_session.RestoreSessionGithubDataAccessInterface;
import use_case.pull_requests.PullRequestDataAccessInterface;

/**
 * Data access object for interacting with the real GitHub API
 */
public class GitHubDataAccessObject implements 
        LoginUserDataAccessInterface,
        RestoreSessionGithubDataAccessInterface,
        PullRequestDataAccessInterface,
        SelectRepositoryDataAccessInterface, LogoutGithubDataAccessInterface, LogoutRepositoryDataAccessInterface,
        SearchRepositoryDataAccessInterface, RepoVisualizerDataAccessInterface, RepositoryHistoryDataAccessInterface {
    /**
     * The most repositories to return when asked for a list. GitHub's limit is 100.
     */
    private static final int RESULT_LIMIT = 100;

    private final GitHubHTTPClient httpClient;
    private final UserFactory userFactory;
    
    private User currentUser;
    private Repository repository;

    /**
     * Creates a data access object that talks to GitHub through the given client.
     * @param httpClient the client used for every request; it holds the session's token
     * @param userFactory the factory used to create users from GitHub's responses
     */
    public GitHubDataAccessObject(GitHubHTTPClient httpClient, UserFactory userFactory) {
        this.httpClient = httpClient;
        this.userFactory = userFactory;
    }

    /**
     * Check the token maps to a real GitHub user
     * @param token the GitHub API token
     * @return true if the token belongs to a GitHub account; false otherwise
     * @throws DataAccessException if GitHub could not be reached, or returned another error
     */
    @Override
    public boolean tokenValid(String token) throws DataAccessException {
        if (token == null || token.isEmpty()) {
            return false;
        }

        try (Response response = httpClient.get("/user", Map.of(), token)) {
            if (response.code() == HTTP_UNAUTHORIZED) {
                return false;
            }
            requireSuccess(response);
            return true;
        }
        catch (IOException e) {
            throw new DataAccessException("Could not reach the GitHub API.", e);
        }
    }

    /**
     * Returns the GitHub user the token belongs to.
     * @param token the GitHub API token
     * @return the user the token belongs to
     * @throws DataAccessException if there was an error along the way
     */
    @Override
    public User getUser(String token) throws DataAccessException {
        try (Response response = httpClient.get("/user", Map.of(), token)) {
            requireSuccess(response);

            final JSONObject user = new JSONObject(response.body().string());
            // name and email are null when the user hasn't made them public
            return userFactory.create(user.getString("login"), user.optString("name", null),
                    user.optString("email", null));
        }
        catch (IOException e) {
            throw new DataAccessException("Could not reach the GitHub API.", e);
        }
        catch (JSONException e) {
            throw new DataAccessException("GitHub API returned an unexpected user.", e);
        }
    }

    /**
     * Set the session token to authenticate future requests.
     * @param token the token to authenticate with
     */
    @Override
    public void setCurrentToken(String token) {
        httpClient.setToken(token);
    }

    /**
     * Set the logged in user.
     * @param user the user to mark as logged in
     */
    @Override
    public void setCurrentUser(User user) {
        currentUser = user;
    }

    @Override 
    public CommitTree getViewingTree() {
        return repository == null ? null : repository.getViewingTree();
    }

    /**
     * Return the user that is currently logged in.
     * @return the current user, or null if no login has succeeded
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Fetches a repository from GitHub by its owner and name, i.e. the part of its URL after github.com.
     * @param ownerUsername the user or organization that owns the repository
     * @param repoName the repository's name
     * @return the repository, or null if it doesn't exist or the session's token can't see it
     * @throws DataAccessException if GitHub could not be reached, or returned another error
     */
    @Override
    public Repository getRepository(String ownerUsername, String repoName) throws DataAccessException {
        // if ownerUsername, or repoName contain a slash or are empty,
        // this would mess up the request
        if (invalidPathSegment(ownerUsername) || invalidPathSegment(repoName)) {
            return null;
        }

        try (Response response = httpClient.get("/repos/" + ownerUsername + "/" + repoName, Map.of())) {
            if (response.code() == HTTP_NOT_FOUND) {
                return null;
            }
            requireSuccess(response);

            final JSONObject repo = new JSONObject(response.body().string());
            // use GitHub's spelling of the username, may include case that we don't have
            final String name = repo.getString("name");
            final String owner = repo.getJSONObject("owner").getString("login");
            final String defaultBranch = repo.optString("default_branch", null);
            return new Repository(name, owner, defaultBranch);
        }
        catch (IOException e) {
            throw new DataAccessException("Could not reach the GitHub API.", e);
        }
        catch (JSONException e) {
            throw new DataAccessException("GitHub API returned an unexpected repository.", e);
        }
    }

    /**
     * Set the repository the user is currently working with.
     * @param repository the repository to mark as current, or null to clear it
     */
    @Override
    public void setCurrentRepository(Repository repository) {
        this.repository = repository;
    }

    /**
     * Return the repository the user is currently working with.
     * @return the current repository, or null if none has been selected
     */
    public Repository getCurrentRepository() {
        return repository;
    }

    /**
     * Populates repository pure tree with the repository being accessed's commits
     */
    public void populateRepositoryTree() throws DataAccessException, ParseException {
        repository.setGitTreePure(fetchRepositoryTree(repository));
    }

    public CommitTree fetchRepositoryTree(Repository selected) throws DataAccessException, ParseException {
        final ArrayList<String> branches = getBranchesFromGithub(selected);
        if (!branches.isEmpty() && selected.defaultBranch != null) {
            branches.remove(selected.defaultBranch);
            branches.add(0, selected.defaultBranch);
        }

        final LinkedHashMap<String, Collection<Commit>> commits = new LinkedHashMap<>();
        for (String branchName : branches) {
            commits.put(branchName, getAllCommitsForBranch(selected, branchName));
        }

        return new CommitTreeFactory().generateCommitTree(commits);
    }

    /**
     * Finds all branches from the Github for the selected repository
     * @return
     * @throws DataAccessException
     */
    public ArrayList<String> getBranchesFromGithub() throws DataAccessException {
        return getBranchesFromGithub(repository);
    }

    public ArrayList<String> getBranchesFromGithub(Repository selected) throws DataAccessException {
        final String endpoint = "/repos/" + selected.owner + "/" + selected.name + "/branches";
        final ArrayList<String> names = new ArrayList<>();
        for (int page = 1; ; page++) {
            final Map<String, String> query = Map.of(
                    "per_page", "100",
                    "page", String.valueOf(page));

            try (Response response = httpClient.get(endpoint, query)) {
                requireSuccess(response);
                final JSONArray branches = new JSONArray(response.body().string());
                for (int i = 0; i < branches.length(); i++) {
                    names.add(branches.getJSONObject(i).getString("name"));
                }
                if (branches.length() < 100) {
                    return names;
                }
            }
            catch (IOException | JSONException exception) {
                throw new DataAccessException("Could not read repository branches.", exception);
            }
        }
    }

    public CommitTree fetchBranchHistory(Repository selected, String branch)
            throws DataAccessException {
        final Collection<Commit> commits = getAllCommitsForBranch(selected, branch);
        return new CommitTreeFactory().generateCommitTree(branch, commits);
    }

    /**
     * Finds all commits under the given branch for the selected repository
     * @param branchName the branch to find commits under
     * @return a collection of those commits
     * @throws DataAccessException fails to reach Github
     * @throws ParseException fails to correctly parse the date given from the json collected for the commit
     */
    public Collection<Commit> getAllCommitsForBranch(String branchName) throws DataAccessException, ParseException {
        return getAllCommitsForBranch(repository, branchName);
    }

    private Collection<Commit> getAllCommitsForBranch(
            Repository selected, String branchName) throws DataAccessException {
        final Collection<Commit> commits = new ArrayList<>();
        final String endpoint = "/repos/" + selected.owner + "/" + selected.name + "/commits";

        try (Response response = httpClient.get(endpoint, Map.of("sha", branchName, "per_page", "100"))) {
            requireSuccess(response);

            final JSONArray items = new JSONArray(response.body().string());

            for (int i = 0; i < items.length(); i++) {
                final JSONObject item = items.getJSONObject(i);
                final JSONObject details = item.getJSONObject("commit");
                final JSONObject author = details.getJSONObject("author");
                final Date date = Date.from(Instant.parse(author.getString("date")));

                final JSONArray parents = item.getJSONArray("parents");
                final List<String> parentShas = new ArrayList<>();
                for (int j = 0; j < parents.length(); j++) {
                    parentShas.add(parents.getJSONObject(j).getString("sha"));
                }
                final String sha = item.getString("sha");
                final String authorName = author.getString("name");
                final String message = details.getString("message");

                commits.add(new Commit(sha, parentShas, authorName, message, date));
            }
        }
        catch (IOException | JSONException | DateTimeException e) {
            throw new DataAccessException("Could not read commit history for " + branchName, e);
        }
        return commits;
    }

    /**
     * Return repositories owned by the logged in user, public and private. Note: these are limited
     * by RESULT_LIMIT, and in alphabetical order by github api, so this may not be an exhaustive list
     * of the user's repositories.
     * @return up to RESULT_LIMIT of the user's own repositories, in whatever order they were given
     * from the api.
     * @throws DataAccessException if GitHub could not be reached, or another error
     */
    @Override
    public List<SearchRepositoryResult> getAccessibleRepositories() throws DataAccessException {
        final Map<String, String> query = Map.of(
                "affiliation", "owner",
                "per_page", String.valueOf(RESULT_LIMIT));
        try (Response response = httpClient.get("/user/repos", query)) {
            requireSuccess(response);

            return toSearchResults(new JSONArray(response.body().string()));
        }
        catch (IOException e) {
            throw new DataAccessException("Could not reach the GitHub API.", e);
        }
        catch (JSONException e) {
            throw new DataAccessException("GitHub API returned an unexpected repository list.", e);
        }
    }

    /**
     * Searches all of GitHub for repositories matching a term, returning at most
     * RESULT_LIMIT of them.
     * @param term the search query
     * @return the best matches, in GitHub's order, or an empty list
     * @throws DataAccessException if GitHub could not be reached, or returned another error
     */
    @Override
    public List<SearchRepositoryResult> getRepositoriesByTerm(String term) throws DataAccessException {
        if (term == null || term.isBlank()) {
            return new ArrayList<>();
        }

        final String searchTerm = term.trim();
        if (searchTerm.matches("[A-Za-z0-9-]+/[A-Za-z0-9_.-]+")) {
            final String[] parts = searchTerm.split("/", 2);
            final Repository match = getRepository(parts[0], parts[1]);
            if (match == null) {
                return List.of();
            }
            return List.of(new SearchRepositoryResult(match.getOwner(), match.getName()));
        }

        final Map<String, String> query = Map.of(
                "q", searchTerm,
                "per_page", String.valueOf(RESULT_LIMIT));
        try (Response response = httpClient.get("/search/repositories", query)) {
            requireSuccess(response);

            final JSONObject results = new JSONObject(response.body().string());
            return toSearchResults(results.getJSONArray("items"));
        }
        catch (IOException e) {
            throw new DataAccessException("Could not reach the GitHub API.", e);
        }
        catch (JSONException e) {
            throw new DataAccessException("GitHub API returned unexpected search results.", e);
        }
    }

    /**
     * Converts GitHub's JSON repository objects into search results per SearchRepository use case's
     * requirements.
     * @param repositories an array of GitHub repository objects
     * @return one result per repository, in the same order
     * @throws JSONException if a repository is missing its name or owner
     */
    private List<SearchRepositoryResult> toSearchResults(JSONArray repositories) {
        final List<SearchRepositoryResult> results = new ArrayList<>();
        for (int i = 0; i < repositories.length(); i++) {
            final JSONObject repo = repositories.getJSONObject(i);
            results.add(new SearchRepositoryResult(
                    repo.getJSONObject("owner").getString("login"), repo.getString("name")));
        }
        return results;
    }

    /**
     * Check that the given value is nonempty, and doesn't contain slashes that could mess up the
     * meaning of a request.
     * @param value the owner or repository name to check
     * @return true if the value is non-empty and contains no slash
     */
    private boolean invalidPathSegment(String value) {
        return value == null || value.isEmpty() || value.contains("/");
    }

    /**
     * Simple wrapper to check for failure based on the http status code: anything that's
     * not 2xx is an error.
     * @param response the response to check
     * @throws DataAccessException if the response's status isn't 2xx
     */
    private void requireSuccess(Response response) throws DataAccessException {
        if (!response.isSuccessful()) {
            throw new DataAccessException("GitHub API returned " + response.code() + errorMessage(response));
        }
    }

    /**
     * Reads the human-readable message GitHub puts in an error response, e.g. "Bad credentials".
     * @param response the failed response
     * @return the message prefixed with ": ", or an empty string if there isn't one
     */
    private String errorMessage(Response response) {
        try {
            final String message = new JSONObject(response.body().string()).optString("message");
            return message.isEmpty() ? "" : ": " + message;
        }
        catch (IOException | JSONException e) {
            return "";
        }
    }

    /**
     * Retrieves all open pull requests from a repository.
     * @param owner the repository owner's username
     * @param repoName the repository's name
     * @return a list of open pull requests
     * @throws DataAccessException if retrieval fails
     */
    @Override
    public List<PullRequest> getOpenPullRequests(
            String owner, String repoName) throws DataAccessException {

        final List<PullRequest> pullRequests = new ArrayList<>();
        final String endpoint = "/repos/" + owner + "/" + repoName + "/pulls";

        int page = 1;
        int count;

        do {
            final Map<String, String> query = Map.of(
                    "state", "open",
                    "sort", "created",
                    "direction", "asc",
                    "per_page", "100",
                    "page", String.valueOf(page)
            );

            try (Response response = httpClient.get(endpoint, query)) {
                requireSuccess(response);

                final JSONArray results = new JSONArray(response.body().string());

                for (int i = 0; i < results.length(); i++) {
                    final JSONObject json = results.getJSONObject(i);
                    final PullRequest pr = new PullRequest();

                    pr.setNumber(json.getInt("number"));
                    pr.setTitle(json.getString("title"));
                    pr.setUser(json.getJSONObject("user").getString("login"));
                    pr.setBody(json.optString("body", ""));
                    pr.setDraft(json.getBoolean("draft"));
                    pr.setCreatedAt(LocalDate.parse(
                            json.getString("created_at"),
                            DateTimeFormatter.ISO_DATE_TIME));

                    pullRequests.add(pr);
                }

                count = results.length();
                page++;
            }
            catch (IOException | JSONException | DateTimeException e) {
                throw new DataAccessException(
                        "Could not retrieve pull requests.", e);
            }

        } while (count == 100);

        return pullRequests;
    }
}
