package com.todolist.app;

import com.todolist.model.Priority;
import com.todolist.model.TaskStatus;
import com.todolist.service.AccountService;
import com.todolist.service.TaskListService;
import com.todolist.service.TaskService;

import java.time.Duration;
import java.time.LocalDate;

/**
 * Loads a sample account. A due date may not be in the past when a task is
 * added, so the clock is set back while the data is created. This makes the
 * overdue tasks of the sample account possible without bypassing any rule.
 */
class DemoData {

    static final String USERNAME = "demo";
    static final String PASSWORD = "demo1234";

    private final AccountService accounts;
    private final TaskListService lists;
    private final TaskService tasks;
    private final AdjustableClock clock;

    DemoData(AccountService accounts, TaskListService lists, TaskService tasks, AdjustableClock clock) {
        this.accounts = accounts;
        this.lists = lists;
        this.tasks = tasks;
        this.clock = clock;
    }

    void load() {
        LocalDate today = LocalDate.now(clock);
        clock.setOffset(Duration.ofDays(-10));

        accounts.register(USERNAME, PASSWORD);
        accounts.login(USERNAME, PASSWORD);
        long course = lists.createList("درس‌ها");
        long home = lists.createList("خانه");
        lists.createList("سفر");

        tasks.addTask(course, "تحویل تمرین پنجم", Priority.HIGH, today.minusDays(3));
        tasks.addTask(home, "پرداخت قبض برق", Priority.MEDIUM, today.minusDays(7));
        tasks.addTask(home, "تمدید کتاب کتابخانه", Priority.LOW, today.minusDays(3));
        long done = tasks.addTask(course, "مطالعهٔ فصل اول", Priority.MEDIUM, today.minusDays(5));
        tasks.changeTaskStatus(done, TaskStatus.DONE);
        tasks.addTask(course, "مرور جزوهٔ معماری", Priority.MEDIUM, today);
        tasks.addTask(home, "خرید میوه", Priority.LOW, null);

        accounts.logout();
        clock.setOffset(Duration.ZERO);
    }
}
