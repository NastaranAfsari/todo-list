package com.todolist.app;

import com.todolist.model.Priority;
import com.todolist.model.TaskStatus;
import com.todolist.service.TodoService;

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

    private final TodoService service;
    private final AdjustableClock clock;

    DemoData(TodoService service, AdjustableClock clock) {
        this.service = service;
        this.clock = clock;
    }

    void load() {
        LocalDate today = LocalDate.now(clock);
        clock.setOffset(Duration.ofDays(-10));

        service.register(USERNAME, PASSWORD);
        service.login(USERNAME, PASSWORD);
        long course = service.createList("درس‌ها");
        long home = service.createList("خانه");
        service.createList("سفر");

        service.addTask(course, "تحویل تمرین پنجم", Priority.HIGH, today.minusDays(3));
        service.addTask(home, "پرداخت قبض برق", Priority.MEDIUM, today.minusDays(7));
        service.addTask(home, "تمدید کتاب کتابخانه", Priority.LOW, today.minusDays(3));
        long done = service.addTask(course, "مطالعهٔ فصل اول", Priority.MEDIUM, today.minusDays(5));
        service.changeTaskStatus(done, TaskStatus.DONE);
        service.addTask(course, "مرور جزوهٔ معماری", Priority.MEDIUM, today);
        service.addTask(home, "خرید میوه", Priority.LOW, null);

        service.logout();
        clock.setOffset(Duration.ZERO);
    }
}
