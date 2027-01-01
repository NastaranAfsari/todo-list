package com.todolist.cli;

import com.todolist.service.ListSummary;
import com.todolist.service.TaskListService;

import java.util.List;

/** Screens for creating, viewing and deleting lists. */
public class TaskListCli {

    private final TaskListService service;
    private final Console console;

    public TaskListCli(TaskListService service, Console console) {
        this.service = service;
        this.console = console;
    }

    void create() {
        long id = service.createList(console.readText("نام فهرست: "));
        console.print("فهرست با شناسهٔ " + id + " ایجاد شد.");
    }

    void showAll() {
        List<ListSummary> lists = service.getLists();
        if (lists.isEmpty()) {
            console.print("هنوز فهرستی ندارید.");
        }
        for (ListSummary list : lists) {
            console.print("شناسه: " + list.id() + " | نام: " + list.name()
                    + " | کارهای باقی‌مانده: " + list.pendingCount());
        }
    }

    void delete() {
        service.deleteList(console.readId("شناسهٔ فهرست: "));
        console.print("فهرست حذف شد.");
    }
}
