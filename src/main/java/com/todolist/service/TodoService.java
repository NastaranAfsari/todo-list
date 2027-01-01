package com.todolist.service;

import com.todolist.exception.DomainException;
import com.todolist.model.ListName;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskList;
import com.todolist.model.TaskStatus;
import com.todolist.model.TaskTitle;
import com.todolist.model.User;
import com.todolist.model.Username;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Runs the use cases of the application and keeps its data in memory. */
public class TodoService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int HASH_ITERATIONS = 600_000;
    private static final int HASH_BITS = 256;
    private static final int SALT_BYTES = 16;

    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TaskList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private final Clock clock;

    private long lastUserId;
    private long lastListId;
    private long lastTaskId;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // Accounts

    public void register(String rawUsername, String password) {
        Username username = new Username(rawUsername);
        if (password == null || password.isBlank()) {
            throw new DomainException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new DomainException("رمز عبور باید دست‌کم ۸ نویسه باشد.");
        }
        if (findUser(username) != null) {
            throw new DomainException("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = new User(++lastUserId, username, hash(password));
        users.put(user.getId(), user);
    }

    public void login(String rawUsername, String password) {
        User user = findUser(new Username(rawUsername));
        if (user == null || !matches(password, user.getPasswordHash())) {
            throw new DomainException("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUser = user;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String getCurrentUsername() {
        return requireUser().getUsername().value();
    }

    // Lists

    public long createList(String rawName) {
        User user = requireUser();
        ListName name = new ListName(rawName);
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(user.getId()) && list.getName().equals(name)) {
                throw new DomainException("فهرستی با این نام از قبل وجود دارد.");
            }
        }
        TaskList list = new TaskList(++lastListId, user.getId(), name);
        lists.put(list.getId(), list);
        return list.getId();
    }

    public List<ListSummary> getLists() {
        User user = requireUser();
        List<ListSummary> result = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(user.getId())) {
                long pending = tasksOf(list.getId()).stream().filter(Task::isPending).count();
                result.add(new ListSummary(list.getId(), list.getName().value(), pending));
            }
        }
        return result;
    }

    public void deleteList(long listId) {
        TaskList list = requireOwnedList(listId);
        if (!tasksOf(list.getId()).isEmpty()) {
            throw new DomainException("فهرست خالی نیست؛ فقط فهرست بدون کار قابل حذف است.");
        }
        lists.remove(list.getId());
    }

    // Tasks

    public long addTask(long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        TaskList list = requireOwnedList(listId);
        Task task = new Task(lastTaskId + 1, list.getId(), new TaskTitle(rawTitle),
                priority, dueDate, today());
        tasks.put(task.getId(), task);
        lastTaskId = task.getId();
        return task.getId();
    }

    public List<Task> getTasks(long listId) {
        return tasksOf(requireOwnedList(listId).getId());
    }

    public Task getTask(long taskId) {
        User user = requireUser();
        Task task = tasks.get(taskId);
        if (task == null || !lists.get(task.getListId()).isOwnedBy(user.getId())) {
            throw notFound();
        }
        return task;
    }

    public void editTask(long taskId, String rawTitle, Priority priority, LocalDate dueDate) {
        getTask(taskId).edit(new TaskTitle(rawTitle), priority, dueDate, today());
    }

    public void changeTaskStatus(long taskId, TaskStatus status) {
        getTask(taskId).changeStatus(status);
    }

    public void deleteTask(long taskId) {
        tasks.remove(getTask(taskId).getId());
    }

    public List<OverdueTask> getOverdueTasks() {
        User user = requireUser();
        List<OverdueTask> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            TaskList list = lists.get(task.getListId());
            if (list.isOwnedBy(user.getId()) && task.isOverdue(today())) {
                result.add(new OverdueTask(task, list.getName().value()));
            }
        }
        result.sort(Comparator
                .comparing((OverdueTask row) -> row.task().getDueDate().orElseThrow())
                .thenComparing(row -> row.task().getId()));
        return result;
    }

    // Helpers

    private User requireUser() {
        if (currentUser == null) {
            throw new DomainException("ابتدا وارد حساب کاربری شوید.");
        }
        return currentUser;
    }

    private TaskList requireOwnedList(long listId) {
        User user = requireUser();
        TaskList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(user.getId())) {
            throw notFound();
        }
        return list;
    }

    private User findUser(Username username) {
        for (User user : users.values()) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private List<Task> tasksOf(long listId) {
        return tasks.values().stream().filter(task -> task.getListId() == listId).toList();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private static DomainException notFound() {
        return new DomainException("مورد یافت نشد");
    }

    private static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return encoder.encodeToString(salt) + ":" + encoder.encodeToString(derive(password, salt));
    }

    private static boolean matches(String password, String storedHash) {
        String[] parts = storedHash.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, derive(password, salt));
    }

    private static byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, HASH_ITERATIONS, HASH_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
