package main;

import model.Employee;
import model.Priority;
import model.Task;
import model.TaskStatus;
import service.TaskService;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final TaskService service = new TaskService();
    private static final Scanner scanner = new Scanner(System.in);
    private static int nextTaskId = 1;
    private static int nextEmployeeId = 1;

    public static void main(String[] args) {
        System.out.println("=== Консольный менеджер задач ===");
        while (true) {
            printMenu();
            System.out.print("Ваш выбор: ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    addEmployee();
                    break;
                case "2":
                    createTask();
                    break;
                case "3":
                    assignTask();
                    break;
                case "4":
                    updateTaskStatus();
                    break;
                case "5":
                    showTasksByEmployee();
                    break;
                case "6":
                    showTasksByStatus();
                    break;
                case "7":
                    showStatistics();
                    break;
                case "0":
                    System.out.println("До свидания!");
                    return;
                default:
                    System.out.println("Неверный ввод. Пожалуйста, выберите пункт меню.");
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("-------------------------------");
        System.out.println("1. Добавить сотрудника");
        System.out.println("2. Создать задачу");
        System.out.println("3. Назначить задачу");
        System.out.println("4. Изменить статус задачи");
        System.out.println("5. Задачи сотрудника");
        System.out.println("6. Задачи по статусу");
        System.out.println("7. Статистика по задачам");
        System.out.println("0. Выход");
        System.out.println("-------------------------------");
    }

    // ========================
    //   1. Добавить сотрудника
    // ========================
    private static void addEmployee() {
        System.out.println("--- Добавление сотрудника ---");
        System.out.print("Имя сотрудника: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Ошибка: имя не может быть пустым.");
            return;
        }
        System.out.print("Роль (например, Developer, QA, Manager): ");
        String role = scanner.nextLine().trim();
        if (role.isEmpty()) {
            System.out.println("Ошибка: роль не может быть пустой.");
            return;
        }
        Employee employee = new Employee(nextEmployeeId++, name, role);
        service.addEmployee(employee);
    }

    // ========================
    //   2. Создать задачу
    // ========================
    private static void createTask() {
        System.out.println("--- Создание задачи ---");
        System.out.print("Название задачи: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Ошибка: название не может быть пустым.");
            return;
        }
        System.out.print("Описание задачи: ");
        String description = scanner.nextLine().trim();

        Priority priority = readPriority();
        if (priority == null) return;

        System.out.print("ID проекта (число): ");
        int projectId = readInt();
        if (projectId < 0) return;

        Task task = new Task(nextTaskId++, title, description, TaskStatus.TODO, priority, projectId);
        service.addTask(task);
    }

    // ========================
    //   3. Назначить задачу
    // ========================
    private static void assignTask() {
        System.out.println("--- Назначение задачи ---");
        if (service.getAllTasks().isEmpty()) {
            System.out.println("Нет доступных задач.");
            return;
        }
        printAllTasks();

        System.out.print("ID задачи: ");
        int taskId = readInt();
        if (taskId < 0) return;

        if (service.getAllEmployees().isEmpty()) {
            System.out.println("Нет зарегистрированных сотрудников. Сначала добавьте сотрудника.");
            return;
        }
        printAllEmployees();

        System.out.print("ID сотрудника: ");
        int employeeId = readInt();
        if (employeeId < 0) return;

        service.assignTask(taskId, employeeId);
    }

    // ========================
    //   4. Изменить статус задачи
    // ========================
    private static void updateTaskStatus() {
        System.out.println("--- Изменение статуса задачи ---");
        if (service.getAllTasks().isEmpty()) {
            System.out.println("Нет доступных задач.");
            return;
        }
        printAllTasks();

        System.out.print("ID задачи: ");
        int taskId = readInt();
        if (taskId < 0) return;

        if (!service.taskExists(taskId)) {
            System.out.println("Ошибка: задача с ID=" + taskId + " не найдена.");
            return;
        }

        TaskStatus newStatus = readStatus();
        if (newStatus == null) return;

        service.updateStatus(taskId, newStatus);
    }

    // ========================
    //   5. Задачи сотрудника
    // ========================
    private static void showTasksByEmployee() {
        System.out.println("--- Задачи сотрудника ---");
        if (service.getAllEmployees().isEmpty()) {
            System.out.println("Нет зарегистрированных сотрудников.");
            return;
        }
        printAllEmployees();

        System.out.print("ID сотрудника: ");
        int employeeId = readInt();
        if (employeeId < 0) return;

        List<Task> tasks = service.getTasksByEmployee(employeeId);
        if (tasks.isEmpty()) {
            System.out.println("У сотрудника нет задач.");
        } else {
            Employee emp = service.getEmployeeById(employeeId);
            System.out.println("Задачи сотрудника " + (emp != null ? emp.getName() : "ID=" + employeeId) + ":");
            for (Task t : tasks) {
                System.out.println("  " + t);
            }
        }
    }

    // ========================
    //   6. Задачи по статусу
    // ========================
    private static void showTasksByStatus() {
        System.out.println("--- Задачи по статусу ---");
        TaskStatus status = readStatus();
        if (status == null) return;

        List<Task> tasks = service.getTasksByStatus(status);
        if (tasks.isEmpty()) {
            System.out.println("Задач со статусом " + status + " нет.");
        } else {
            System.out.println("Задачи со статусом " + status + " (" + tasks.size() + "):");
            for (Task t : tasks) {
                System.out.println("  " + t);
            }
        }
    }

    // ========================
    //   7. Статистика
    // ========================
    private static void showStatistics() {
        System.out.println("--- Статистика по задачам ---");

        // Количество задач по статусам
        Map<TaskStatus, Integer> counts = service.getTaskCountByStatus();
        System.out.println("Количество задач по статусам:");
        for (TaskStatus status : TaskStatus.values()) {
            System.out.println("  " + status + ": " + counts.get(status));
        }

        // Задачи с HIGH приоритетом
        List<Task> highPriority = service.getHighPriorityTasks();
        System.out.println("\nЗадачи с HIGH приоритетом (" + highPriority.size() + "):");
        if (highPriority.isEmpty()) {
            System.out.println("  (нет)");
        } else {
            for (Task t : highPriority) {
                System.out.println("  " + t);
            }
        }

        // Сотрудник с наибольшим числом незавершённых задач
        Employee busiest = service.getEmployeeWithMostUnfinishedTasks();
        System.out.println("\nСотрудник с наибольшим числом незавершённых задач:");
        if (busiest == null) {
            System.out.println("  (нет данных)");
        } else {
            System.out.println("  " + busiest);
        }

        // Поиск задачи по названию
        System.out.print("\nПоиск задачи по части названия (Enter — пропустить): ");
        String keyword = scanner.nextLine().trim();
        if (!keyword.isEmpty()) {
            List<Task> found = service.searchTasksByTitle(keyword);
            if (found.isEmpty()) {
                System.out.println("Задачи по запросу \"" + keyword + "\" не найдены.");
            } else {
                System.out.println("Найдено задач: " + found.size());
                for (Task t : found) {
                    System.out.println("  " + t);
                }
            }
        }
    }

    // ========================
    //   Вспомогательные методы
    // ========================

    private static void printAllTasks() {
        System.out.println("Список задач:");
        for (Task t : service.getAllTasks()) {
            System.out.println("  [" + t.getId() + "] " + t.getTitle()
                    + " | " + t.getStatus() + " | " + t.getPriority());
        }
    }

    private static void printAllEmployees() {
        System.out.println("Список сотрудников:");
        for (Employee e : service.getAllEmployees()) {
            System.out.println("  [" + e.getId() + "] " + e.getName() + " (" + e.getRole() + ")");
        }
    }

    private static int readInt() {
        String line = scanner.nextLine().trim();
        try {
            int value = Integer.parseInt(line);
            if (value < 0) {
                System.out.println("Ошибка: значение должно быть положительным числом.");
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите корректное целое число.");
            return -1;
        }
    }

    private static Priority readPriority() {
        System.out.println("Приоритет: 1 — LOW, 2 — MEDIUM, 3 — HIGH");
        System.out.print("Выберите приоритет: ");
        String input = scanner.nextLine().trim();
        switch (input) {
            case "1": return Priority.LOW;
            case "2": return Priority.MEDIUM;
            case "3": return Priority.HIGH;
            default:
                System.out.println("Ошибка: неверный приоритет. Допустимые значения: 1, 2, 3.");
                return null;
        }
    }

    private static TaskStatus readStatus() {
        System.out.println("Статус: 1 — TODO, 2 — IN_PROGRESS, 3 — DONE");
        System.out.print("Выберите статус: ");
        String input = scanner.nextLine().trim();
        switch (input) {
            case "1": return TaskStatus.TODO;
            case "2": return TaskStatus.IN_PROGRESS;
            case "3": return TaskStatus.DONE;
            default:
                System.out.println("Ошибка: неверный статус. Допустимые значения: 1, 2, 3.");
                return null;
        }
    }
}
