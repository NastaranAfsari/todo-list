package com.todolist.cli;

import com.todolist.exception.DomainException;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.service.ListSummary;
import com.todolist.service.OverdueTask;
import com.todolist.service.TodoService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Text menu of the application. */
public class TodoCli {

    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;
    private boolean running = true;

    public TodoCli(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void start() {
        out.println("=== مدیریت کارهای روزانه ===");
        while (running) {
            try {
                if (service.isLoggedIn()) {
                    showUserMenu();
                } else {
                    showGuestMenu();
                }
            } catch (DomainException e) {
                out.println(e.getMessage());
            } catch (EndOfInputException e) {
                running = false;
            }
        }
        out.println("پایان برنامه.");
    }

    private void showGuestMenu() {
        out.println();
        out.println("منوی مهمان");
        out.println("1. ثبت‌نام");
        out.println("2. ورود");
        out.println("0. پایان برنامه");
        switch (readMenuChoice()) {
            case "1" -> register();
            case "2" -> login();
            case "0" -> running = false;
            default -> out.println("گزینهٔ واردشده معتبر نیست.");
        }
    }

    private void showUserMenu() {
        out.println();
        out.println("منوی کاربر: " + service.getCurrentUsername());
        out.println("1. ایجاد فهرست");
        out.println("2. مشاهدهٔ فهرست‌ها");
        out.println("3. حذف فهرست");
        out.println("4. افزودن کار");
        out.println("5. مشاهدهٔ کارهای یک فهرست");
        out.println("6. ویرایش کار");
        out.println("7. تغییر وضعیت کار");
        out.println("8. حذف کار");
        out.println("9. مشاهدهٔ کارهای عقب‌افتاده");
        out.println("10. خروج از حساب");
        out.println("0. پایان برنامه");
        switch (readMenuChoice()) {
            case "1" -> createList();
            case "2" -> showLists();
            case "3" -> deleteList();
            case "4" -> addTask();
            case "5" -> showTasks();
            case "6" -> editTask();
            case "7" -> changeTaskStatus();
            case "8" -> deleteTask();
            case "9" -> showOverdueTasks();
            case "10" -> logout();
            case "0" -> running = false;
            default -> out.println("گزینهٔ واردشده معتبر نیست.");
        }
    }

    private void register() {
        String username = readText("نام کاربری: ");
        String password = readText("رمز عبور (دست‌کم ۸ نویسه): ");
        service.register(username, password);
        out.println("حساب کاربری ساخته شد. اکنون می‌توانید وارد شوید.");
    }

    private void login() {
        String username = readText("نام کاربری: ");
        String password = readText("رمز عبور: ");
        service.login(username, password);
        out.println("با موفقیت وارد شدید.");
    }

    private void logout() {
        service.logout();
        out.println("از حساب خارج شدید.");
    }

    private void createList() {
        long id = service.createList(readText("نام فهرست: "));
        out.println("فهرست با شناسهٔ " + id + " ایجاد شد.");
    }

    private void showLists() {
        List<ListSummary> lists = service.getLists();
        if (lists.isEmpty()) {
            out.println("هنوز فهرستی ندارید.");
            return;
        }
        for (ListSummary list : lists) {
            out.println("شناسه: " + list.id() + " | نام: " + list.name()
                    + " | کارهای باقی‌مانده: " + list.pendingCount());
        }
    }

    private void deleteList() {
        service.deleteList(readId("شناسهٔ فهرست: "));
        out.println("فهرست حذف شد.");
    }

    private void addTask() {
        long listId = readId("شناسهٔ فهرست: ");
        String title = readText("عنوان: ");
        Priority priority = parsePriority(readText("اولویت (1: کم، 2: متوسط، 3: زیاد): "));
        String date = readText("مهلت به شکل YYYY-MM-DD (خالی: بدون مهلت): ");
        long id = service.addTask(listId, title, priority, date.isBlank() ? null : parseDate(date));
        out.println("کار با شناسهٔ " + id + " افزوده شد.");
    }

    private void showTasks() {
        List<Task> tasks = service.getTasks(readId("شناسهٔ فهرست: "));
        if (tasks.isEmpty()) {
            out.println("این فهرست خالی است.");
            return;
        }
        for (Task task : tasks) {
            out.println(describe(task));
        }
    }

    private void editTask() {
        Task task = service.getTask(readId("شناسهٔ کار: "));
        out.println(describe(task));
        out.println("برای حفظ مقدار فعلی، ورودی را خالی بگذارید.");

        String title = readText("عنوان جدید: ");
        if (title.isEmpty()) {
            title = task.getTitle().value();
        }
        String priorityText = readText("اولویت جدید (1: کم، 2: متوسط، 3: زیاد): ");
        Priority priority = priorityText.isEmpty() ? task.getPriority() : parsePriority(priorityText);
        String dateText = readText("مهلت جدید به شکل YYYY-MM-DD (خط تیره: حذف مهلت): ");
        LocalDate dueDate;
        if (dateText.isEmpty()) {
            dueDate = task.getDueDate().orElse(null);
        } else if (dateText.strip().equals("-")) {
            dueDate = null;
        } else {
            dueDate = parseDate(dateText);
        }

        service.editTask(task.getId(), title, priority, dueDate);
        out.println("کار ویرایش شد.");
    }

    private void changeTaskStatus() {
        long id = readId("شناسهٔ کار: ");
        TaskStatus status = switch (readText("وضعیت جدید (1: انجام‌شده، 2: انجام‌نشده): ").strip()) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.PENDING;
            default -> throw new DomainException("وضعیت واردشده معتبر نیست.");
        };
        service.changeTaskStatus(id, status);
        out.println("وضعیت کار تغییر کرد.");
    }

    private void deleteTask() {
        Task task = service.getTask(readId("شناسهٔ کار: "));
        out.println(describe(task));
        String answer = readText("برای تأیید حذف عدد 1 را وارد کنید (هر ورودی دیگر: انصراف): ");
        if (!answer.strip().equals("1")) {
            out.println("حذف لغو شد.");
            return;
        }
        service.deleteTask(task.getId());
        out.println("کار حذف شد.");
    }

    private void showOverdueTasks() {
        List<OverdueTask> overdueTasks = service.getOverdueTasks();
        if (overdueTasks.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای ندارید.");
            return;
        }
        for (OverdueTask row : overdueTasks) {
            out.println(describe(row.task()) + " | فهرست: " + row.listName());
        }
    }

    private String describe(Task task) {
        String priority = switch (task.getPriority()) {
            case LOW -> "کم";
            case MEDIUM -> "متوسط";
            case HIGH -> "زیاد";
        };
        return "شناسه: " + task.getId()
                + " | عنوان: " + task.getTitle()
                + " | اولویت: " + priority
                + " | مهلت: " + task.getDueDate().map(LocalDate::toString).orElse("بدون مهلت")
                + " | وضعیت: " + (task.isPending() ? "انجام‌نشده" : "انجام‌شده");
    }

    private String readMenuChoice() {
        return readText("انتخاب شما: ").strip();
    }

    private String readText(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInputException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private long readId(String prompt) {
        try {
            return Long.parseLong(readText(prompt).strip());
        } catch (NumberFormatException e) {
            throw new DomainException("شناسه باید یک عدد صحیح باشد.");
        }
    }

    private Priority parsePriority(String text) {
        return switch (text.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new DomainException("اولویت واردشده معتبر نیست.");
        };
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new DomainException("تاریخ واردشده معتبر نیست.");
        }
    }
}
