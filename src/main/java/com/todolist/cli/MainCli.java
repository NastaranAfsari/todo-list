package com.todolist.cli;

import com.todolist.exception.DataAccessException;
import com.todolist.exception.DomainException;

import java.util.List;

/** Shows the menu that fits the login state until the user ends the program. */
public class MainCli {

    private final Console console;
    private final AccountCli accountCli;
    private final Menu guestMenu;
    private final Menu userMenu;
    private boolean running = true;

    public MainCli(Console console, AccountCli accountCli, TaskListCli taskListCli, TaskCli taskCli) {
        this.console = console;
        this.accountCli = accountCli;
        this.guestMenu = new Menu(console, List.of(
                new MenuItem("1", "ثبت‌نام", accountCli::register),
                new MenuItem("2", "ورود", accountCli::login),
                new MenuItem("0", "پایان برنامه", this::stop)));
        this.userMenu = new Menu(console, List.of(
                new MenuItem("1", "ایجاد فهرست", taskListCli::create),
                new MenuItem("2", "مشاهدهٔ فهرست‌ها", taskListCli::showAll),
                new MenuItem("3", "حذف فهرست", taskListCli::delete),
                new MenuItem("4", "افزودن کار", taskCli::add),
                new MenuItem("5", "مشاهدهٔ کارهای یک فهرست", taskCli::showList),
                new MenuItem("6", "ویرایش کار", taskCli::edit),
                new MenuItem("7", "تغییر وضعیت کار", taskCli::changeStatus),
                new MenuItem("8", "حذف کار", taskCli::delete),
                new MenuItem("9", "مشاهدهٔ کارهای عقب‌افتاده", taskCli::showOverdue),
                new MenuItem("10", "خروج از حساب", accountCli::logout),
                new MenuItem("0", "پایان برنامه", this::stop)));
    }

    public void start() {
        console.print("=== مدیریت کارهای روزانه ===");
        while (running) {
            try {
                showMenu();
            } catch (DomainException | InvalidInputException e) {
                console.print(e.getMessage());
            } catch (DataAccessException e) {
                console.print("دسترسی به داده‌ها ممکن نیست. دوباره تلاش کنید.");
            } catch (EndOfInputException e) {
                stop();
            }
        }
        console.print("پایان برنامه.");
    }

    private void showMenu() {
        if (accountCli.isLoggedIn()) {
            userMenu.show("منوی کاربر: " + accountCli.currentUsername());
        } else {
            guestMenu.show("منوی مهمان");
        }
    }

    private void stop() {
        running = false;
    }
}
