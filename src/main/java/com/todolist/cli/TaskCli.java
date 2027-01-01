package com.todolist.cli;

import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.service.OverdueTask;
import com.todolist.service.TaskService;

import java.time.LocalDate;
import java.util.List;

/** Screens for working with tasks. */
public class TaskCli {

    private static final String REMOVE_DUE_DATE = "-";
    private static final String CONFIRM = "1";

    private final TaskService service;
    private final Console console;

    public TaskCli(TaskService service, Console console) {
        this.service = service;
        this.console = console;
    }

    void add() {
        long listId = console.readId("شناسهٔ فهرست: ");
        String title = console.readText("عنوان: ");
        Priority priority = parsePriority(console.readText("اولویت (1: کم، 2: متوسط، 3: زیاد): "));
        String date = console.readText("مهلت به شکل YYYY-MM-DD (خالی: بدون مهلت): ");
        LocalDate dueDate = date.isBlank() ? null : Console.parseDate(date);

        long id = service.addTask(listId, title, priority, dueDate);
        console.print("کار با شناسهٔ " + id + " افزوده شد.");
    }

    void showList() {
        List<Task> tasks = service.getTasks(console.readId("شناسهٔ فهرست: "));
        if (tasks.isEmpty()) {
            console.print("این فهرست خالی است.");
        }
        for (Task task : tasks) {
            console.print(describe(task));
        }
    }

    void edit() {
        Task task = service.getTask(console.readId("شناسهٔ کار: "));
        console.print(describe(task));
        console.print("برای حفظ مقدار فعلی، ورودی را خالی بگذارید.");
        String title = readNewTitle(task);
        Priority priority = readNewPriority(task);
        LocalDate dueDate = readNewDueDate(task);

        service.editTask(task.getId(), title, priority, dueDate);
        console.print("کار ویرایش شد.");
    }

    void changeStatus() {
        long id = console.readId("شناسهٔ کار: ");
        TaskStatus status = parseStatus(console.readText("وضعیت جدید (1: انجام‌شده، 2: انجام‌نشده): "));
        service.changeTaskStatus(id, status);
        console.print("وضعیت کار تغییر کرد.");
    }

    void delete() {
        Task task = service.getTask(console.readId("شناسهٔ کار: "));
        console.print(describe(task));
        String answer = console.readText("برای تأیید حذف عدد 1 را وارد کنید (هر ورودی دیگر: انصراف): ");
        if (!answer.strip().equals(CONFIRM)) {
            console.print("حذف لغو شد.");
            return;
        }
        service.deleteTask(task.getId());
        console.print("کار حذف شد.");
    }

    void showOverdue() {
        List<OverdueTask> overdueTasks = service.getOverdueTasks();
        if (overdueTasks.isEmpty()) {
            console.print("کار عقب‌افتاده‌ای ندارید.");
        }
        for (OverdueTask row : overdueTasks) {
            console.print(describe(row.task()) + " | فهرست: " + row.listName());
        }
    }

    private String readNewTitle(Task task) {
        String text = console.readText("عنوان جدید: ");
        return text.isEmpty() ? task.getTitle().value() : text;
    }

    private Priority readNewPriority(Task task) {
        String text = console.readText("اولویت جدید (1: کم، 2: متوسط، 3: زیاد): ");
        return text.isEmpty() ? task.getPriority() : parsePriority(text);
    }

    private LocalDate readNewDueDate(Task task) {
        String text = console.readText("مهلت جدید به شکل YYYY-MM-DD (خط تیره: حذف مهلت): ");
        if (text.isEmpty()) {
            return task.getDueDate().orElse(null);
        }
        return text.strip().equals(REMOVE_DUE_DATE) ? null : Console.parseDate(text);
    }

    private static Priority parsePriority(String text) {
        return switch (text.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new InvalidInputException("اولویت واردشده معتبر نیست.");
        };
    }

    private static TaskStatus parseStatus(String text) {
        return switch (text.strip()) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.PENDING;
            default -> throw new InvalidInputException("وضعیت واردشده معتبر نیست.");
        };
    }

    private static String describe(Task task) {
        return "شناسه: " + task.getId()
                + " | عنوان: " + task.getTitle()
                + " | اولویت: " + label(task.getPriority())
                + " | مهلت: " + task.getDueDate().map(LocalDate::toString).orElse("بدون مهلت")
                + " | وضعیت: " + (task.isPending() ? "انجام‌نشده" : "انجام‌شده");
    }

    private static String label(Priority priority) {
        return switch (priority) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
    }
}
