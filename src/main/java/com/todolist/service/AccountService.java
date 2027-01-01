package com.todolist.service;

import com.todolist.exception.DomainException;
import com.todolist.model.User;
import com.todolist.model.Username;
import com.todolist.repository.UserRepository;

/** Runs the account use cases: registration, login and logout (stories 1 to 3). */
public class AccountService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final Session session;

    public AccountService(UserRepository users, PasswordHasher passwordHasher, Session session) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.session = session;
    }

    public void register(String rawUsername, String password) {
        Username username = new Username(rawUsername);
        requireValidPassword(password);
        if (users.findByUsername(username).isPresent()) {
            throw new DomainException("این نام کاربری قبلاً ثبت شده است.");
        }
        users.save(new User(users.nextId(), username, passwordHasher.hash(password)));
    }

    public void login(String rawUsername, String password) {
        User user = users.findByUsername(new Username(rawUsername))
                .filter(found -> passwordHasher.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new DomainException("نام کاربری یا رمز عبور نادرست است."));
        session.open(user);
    }

    public void logout() {
        session.close();
    }

    public boolean isLoggedIn() {
        return session.isOpen();
    }

    public String getCurrentUsername() {
        return session.requireUser().getUsername().value();
    }

    private static void requireValidPassword(String password) {
        if (password == null || password.isBlank()) {
            throw new DomainException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new DomainException("رمز عبور باید دست‌کم ۸ نویسه باشد.");
        }
    }
}
