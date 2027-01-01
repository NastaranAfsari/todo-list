package com.todolist.cli;

import com.todolist.service.AccountService;

/** Screens for registration, login and logout. */
public class AccountCli {

    private final AccountService service;
    private final Console console;

    public AccountCli(AccountService service, Console console) {
        this.service = service;
        this.console = console;
    }

    void register() {
        String username = console.readText("نام کاربری: ");
        String password = console.readText("رمز عبور (دست‌کم ۸ نویسه): ");
        service.register(username, password);
        console.print("حساب کاربری ساخته شد. اکنون می‌توانید وارد شوید.");
    }

    void login() {
        String username = console.readText("نام کاربری: ");
        String password = console.readText("رمز عبور: ");
        service.login(username, password);
        console.print("با موفقیت وارد شدید.");
    }

    void logout() {
        service.logout();
        console.print("از حساب خارج شدید.");
    }

    boolean isLoggedIn() {
        return service.isLoggedIn();
    }

    String currentUsername() {
        return service.getCurrentUsername();
    }
}
