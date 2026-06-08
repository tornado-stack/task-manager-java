package service;

import model.Employee;
import model.Priority;
import model.Task;
import model.TaskStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskService {

    private final List<Task> tasks = new ArrayList<>();
    private final List<Employee> employees = new ArrayList<>();

    private final HashMap<Integer, Task> taskMap = new HashMap<>();
    private final HashMap<Integer, Employee> employeeMap = new HashMap<>();

    // ========================
    //   Таск 2 — Бизнес-логика
    // ========================

    public void addEmployee(Employee employee) {
        if (employeeMap.containsKey(employee.getId())) {
            System.out.println("Ошибка: сотрудник с ID=" + employee.getId() + " уже существует.");
            return;
        }
        employees.add(employee);
        employeeMap.put(employee.getId(), employee);
        System.out.println("Сотрудник добавлен: " + employee);
    }

    public void addTask(Task task) {
        if (taskMap.containsKey(task.getId())) {
            System.out.println("Ошибка: задача с ID=" + task.getId() + " уже существует.");
            return;
        }
        tasks.add(task);
        taskMap.put(task.getId(), task);
        System.out.println("Задача создана: " + task);
    }

    public void assignTask(int taskId, int employeeId) {
        Task task = taskMap.get(taskId);
        if (task == null) {
            System.out.println("Ошибка: задача с ID=" + taskId + " не найдена.");
            return;
        }
        if (!employeeMap.containsKey(employeeId)) {
            System.out.println("Ошибка: сотрудник с ID=" + employeeId + " не существует. Назначение невозможно.");
            return;
        }
        task.setAssigneeId(employeeId);
        Employee emp = employeeMap.get(employeeId);
        System.out.println("Задача \"" + task.getTitle() + "\" назначена сотруднику " + emp.getName() + ".");
    }

    public void updateStatus(int taskId, TaskStatus newStatus) {
        Task task = taskMap.get(taskId);
        if (task == null) {
            System.out.println("Ошибка: задача с ID=" + taskId + " не найдена.");
            return;
        }
        TaskStatus oldStatus = task.getStatus();
        task.setStatus(newStatus);
        System.out.println("Статус задачи \"" + task.getTitle() + "\" изменён: " + oldStatus + " → " + newStatus);
    }

    public List<Task> getTasksByEmployee(int employeeId) {
        if (!employeeMap.containsKey(employeeId)) {
            System.out.println("Ошибка: сотрудник с ID=" + employeeId + " не найден.");
            return new ArrayList<>();
        }
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getAssigneeId() == employeeId) {
                result.add(task);
            }
        }
        return result;
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }
        return result;
    }

    // ========================
    //   Таск 3 — Аналитика
    // ========================

    public List<Task> getHighPriorityTasks() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getPriority() == Priority.HIGH) {
                result.add(task);
            }
        }
        return result;
    }

    public Map<TaskStatus, Integer> getTaskCountByStatus() {
        Map<TaskStatus, Integer> counts = new HashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            counts.put(status, 0);
        }
        for (Task task : tasks) {
            counts.put(task.getStatus(), counts.get(task.getStatus()) + 1);
        }
        return counts;
    }

    public Employee getEmployeeWithMostUnfinishedTasks() {
        if (employees.isEmpty()) {
            return null;
        }
        Map<Integer, Integer> unfinishedCount = new HashMap<>();
        for (Employee emp : employees) {
            unfinishedCount.put(emp.getId(), 0);
        }
        for (Task task : tasks) {
            if (task.getStatus() != TaskStatus.DONE && task.getAssigneeId() != -1) {
                Integer count = unfinishedCount.get(task.getAssigneeId());
                if (count != null) {
                    unfinishedCount.put(task.getAssigneeId(), count + 1);
                }
            }
        }
        int maxCount = -1;
        Employee busiest = null;
        for (Map.Entry<Integer, Integer> entry : unfinishedCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                busiest = employeeMap.get(entry.getKey());
            }
        }
        return busiest;
    }

    public List<Task> searchTasksByTitle(String keyword) {
        List<Task> result = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        for (Task task : tasks) {
            if (task.getTitle().toLowerCase().contains(lowerKeyword)) {
                result.add(task);
            }
        }
        return result;
    }

    // ========================
    //   Вспомогательные методы
    // ========================

    public boolean employeeExists(int employeeId) {
        return employeeMap.containsKey(employeeId);
    }

    public boolean taskExists(int taskId) {
        return taskMap.containsKey(taskId);
    }

    public Employee getEmployeeById(int id) {
        return employeeMap.get(id);
    }

    public Task getTaskById(int id) {
        return taskMap.get(id);
    }

    public List<Employee> getAllEmployees() {
        return employees;
    }

    public List<Task> getAllTasks() {
        return tasks;
    }
}
