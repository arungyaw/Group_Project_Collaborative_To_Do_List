import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Enum for task status
enum TaskStatus {
    PENDING, IN_PROGRESS, COMPLETED
}

// Enum for task category
enum TaskCategory {
    WORK, PERSONAL, SHOPPING, URGENT, OTHER
}

// Task class representing individual tasks
class Task {
    private static int idCounter = 0;
    private final int id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskCategory category;
    private String assignedTo;
    private final String createdBy;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(String title, String description, TaskCategory category, String createdBy, String assignedTo) {
        this.id = ++idCounter;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = TaskStatus.PENDING;
        this.createdBy = createdBy;
        this.assignedTo = assignedTo;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskStatus getStatus() { return status; }
    public TaskCategory getCategory() { return category; }
    public String getAssignedTo() { return assignedTo; }
    public String getCreatedBy() { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters with update timestamp
    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public void setCategory(TaskCategory category) {
        this.category = category;
        this.updatedAt = LocalDateTime.now();
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("[ID: %d] %s | Status: %s | Category: %s | Assigned: %s | Created by: %s | Created: %s",
                id, title, status, category, assignedTo, createdBy, createdAt.format(formatter));
    }
}

// User class
class User {
    private final String username;
    private final String email;

    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return username.equals(user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    @Override
    public String toString() {
        return username + " (" + email + ")";
    }
}

// Thread-safe TaskManager with concurrent access support
class TaskManager {
    private final ConcurrentHashMap<Integer, Task> tasks;
    private final ConcurrentHashMap<String, User> users;
    private final ReadWriteLock lock;

    public TaskManager() {
        this.tasks = new ConcurrentHashMap<>();
        this.users = new ConcurrentHashMap<>();
        this.lock = new ReentrantReadWriteLock();
    }

    // User management
    public void registerUser(String username, String email) {
        users.putIfAbsent(username, new User(username, email));
    }

    public User getUser(String username) {
        return users.get(username);
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // Task operations
    public Task addTask(String title, String description, TaskCategory category, String createdBy, String assignedTo) {
        lock.writeLock().lock();
        try {
            Task task = new Task(title, description, category, createdBy, assignedTo);
            tasks.put(task.getId(), task);
            return task;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public boolean removeTask(int taskId) {
        lock.writeLock().lock();
        try {
            return tasks.remove(taskId) != null;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Task getTask(int taskId) {
        lock.readLock().lock();
        try {
            return tasks.get(taskId);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void updateTaskStatus(int taskId, TaskStatus status) {
        lock.writeLock().lock();
        try {
            Task task = tasks.get(taskId);
            if (task != null) {
                task.setStatus(status);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void reassignTask(int taskId, String newAssignee) {
        lock.writeLock().lock();
        try {
            Task task = tasks.get(taskId);
            if (task != null) {
                task.setAssignedTo(newAssignee);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    // View operations
    public List<Task> getAllTasks() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(tasks.values());
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<Task> getTasksForUser(String username) {
        lock.readLock().lock();
        try {
            return tasks.values().stream()
                    .filter(t -> t.getAssignedTo().equals(username))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<Task> getTasksByCategory(TaskCategory category) {
        lock.readLock().lock();
        try {
            return tasks.values().stream()
                    .filter(t -> t.getCategory() == category)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        lock.readLock().lock();
        try {
            return tasks.values().stream()
                    .filter(t -> t.getStatus() == status)
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
}

// Simulated user session running in a separate thread
class UserSession implements Runnable {
    private final TaskManager taskManager;
    private final String username;
    private final Random random;

    public UserSession(TaskManager taskManager, String username) {
        this.taskManager = taskManager;
        this.username = username;
        this.random = new Random();
    }

    @Override
    public void run() {
        try {
            // Simulate various user actions
            for (int i = 0; i < 3; i++) {
                int action = random.nextInt(4);
                
                switch (action) {
                    case 0: // Add task
                        String title = "Task from " + username + " #" + i;
                        Task task = taskManager.addTask(
                            title,
                            "Description for task " + i,
                            TaskCategory.values()[random.nextInt(TaskCategory.values().length)],
                            username,
                            username
                        );
                        System.out.println("[" + username + "] Created: " + task.getTitle());
                        break;
                        
                    case 1: // View tasks
                        List<Task> userTasks = taskManager.getTasksForUser(username);
                        System.out.println("[" + username + "] Has " + userTasks.size() + " tasks");
                        break;
                        
                    case 2: // Update task status
                        List<Task> tasks = taskManager.getTasksForUser(username);
                        if (!tasks.isEmpty()) {
                            Task t = tasks.get(0);
                            taskManager.updateTaskStatus(t.getId(), TaskStatus.COMPLETED);
                            System.out.println("[" + username + "] Completed task: " + t.getTitle());
                        }
                        break;
                        
                    case 3: // View all tasks
                        int totalTasks = taskManager.getAllTasks().size();
                        System.out.println("[" + username + "] Total tasks in system: " + totalTasks);
                        break;
                }
                
                Thread.sleep(random.nextInt(500) + 200);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

// Main application
public class toDo {
    private static final Scanner scanner = new Scanner(System.in);
    private static final TaskManager taskManager = new TaskManager();
    private static String currentUser = null;

    public static void main(String[] args) {
        System.out.println("=== Collaborative To-Do List Application ===\n");
        
        // Register some default users
        taskManager.registerUser("alice", "alice@example.com");
        taskManager.registerUser("bob", "bob@example.com");
        taskManager.registerUser("charlie", "charlie@example.com");
        
        // Demo: Simulate concurrent access
        demonstrateConcurrency();
        
        // Interactive mode
        interactiveMode();
    }

    private static void demonstrateConcurrency() {
        System.out.println("--- Demonstrating Concurrent Access ---");
        System.out.println("Running 3 user sessions concurrently...\n");
        
        ExecutorService executor = Executors.newFixedThreadPool(3);
        
        executor.submit(new UserSession(taskManager, "alice"));
        executor.submit(new UserSession(taskManager, "bob"));
        executor.submit(new UserSession(taskManager, "charlie"));
        
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("\n--- Concurrent Demo Complete ---\n");
    }

    private static void interactiveMode() {
        boolean running = true;
        
        while (running) {
            if (currentUser == null) {
                login();
            }
            
            displayMenu();
            int choice = getIntInput("Enter choice: ");
    
            switch (choice) {
                case 1:
                    addTask();
                    break;
                case 2:
                    viewMyTasks();
                    break;
                case 3:
                    viewAllTasks();
                    break;
                case 4:
                    updateTaskStatus();
                    break;
                case 5:
                    removeTask();
                    break;
                case 6:
                    viewTasksByCategory();
                    break;
                case 7:
                    viewTasksByStatus();
                    break;
                case 8:
                    viewUsers();
                    break;
                case 9:
                    logout();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
            
            System.out.println();
        }
        
        System.out.println("Goodbye!");
    }

    private static void login() {
        System.out.println("Available users: " + taskManager.getAllUsers());
        System.out.print("Enter username (or 'new' to register): ");
        String username = scanner.nextLine().trim();
        
        if (username.equals("new")) {
            System.out.print("New username: ");
            username = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            taskManager.registerUser(username, email);
            System.out.println("User registered!");
        }
        
        currentUser = username;
        System.out.println("Logged in as: " + currentUser + "\n");
    }

    private static void logout() {
        currentUser = null;
        System.out.println("Logged out.");
    }

    private static void displayMenu() {
        System.out.println("=== Menu (User: " + currentUser + ") ===");
        System.out.println("1. Add Task");
        System.out.println("2. View My Tasks");
        System.out.println("3. View All Tasks");
        System.out.println("4. Update Task Status");
        System.out.println("5. Remove Task");
        System.out.println("6. View Tasks by Category");
        System.out.println("7. View Tasks by Status");
        System.out.println("8. View Users");
        System.out.println("9. Logout");
        System.out.println("0. Exit");
    }

    private static void addTask() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        
        System.out.println("Categories: " + Arrays.toString(TaskCategory.values()));
        System.out.print("Category: ");
        String catStr = scanner.nextLine().toUpperCase();
        TaskCategory category = TaskCategory.valueOf(catStr);
        
        System.out.print("Assign to (username): ");
        String assignee = scanner.nextLine();
        
        Task task = taskManager.addTask(title, description, category, currentUser, assignee);
        System.out.println("Task created: " + task);
    }

    private static void viewMyTasks() {
        List<Task> tasks = taskManager.getTasksForUser(currentUser);
        displayTasks(tasks, "My Tasks");
    }

    private static void viewAllTasks() {
        List<Task> tasks = taskManager.getAllTasks();
        displayTasks(tasks, "All Tasks");
    }

    private static void viewTasksByCategory() {
        System.out.println("Categories: " + Arrays.toString(TaskCategory.values()));
        System.out.print("Category: ");
        String catStr = scanner.nextLine().toUpperCase();
        TaskCategory category = TaskCategory.valueOf(catStr);
        
        List<Task> tasks = taskManager.getTasksByCategory(category);
        displayTasks(tasks, category + " Tasks");
    }

    private static void viewTasksByStatus() {
        System.out.println("Status: " + Arrays.toString(TaskStatus.values()));
        System.out.print("Status: ");
        String statusStr = scanner.nextLine().toUpperCase();
        TaskStatus status = TaskStatus.valueOf(statusStr);
        
        List<Task> tasks = taskManager.getTasksByStatus(status);
        displayTasks(tasks, status + " Tasks");
    }

    private static void displayTasks(List<Task> tasks, String header) {
        System.out.println("\n--- " + header + " ---");
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
        } else {
            tasks.forEach(System.out::println);
        }
    }

    private static void updateTaskStatus() {
        int taskId = getIntInput("Task ID: ");
        Task task = taskManager.getTask(taskId);
        
        if (task == null) {
            System.out.println("Task not found!");
            return;
        }
        
        System.out.println("Current task: " + task);
        System.out.println("Status options: " + Arrays.toString(TaskStatus.values()));
        System.out.print("New status: ");
        String statusStr = scanner.nextLine().toUpperCase();
        TaskStatus status = TaskStatus.valueOf(statusStr);
        
        taskManager.updateTaskStatus(taskId, status);
        System.out.println("Task updated!");
    }

    private static void removeTask() {
        int taskId = getIntInput("Task ID to remove: ");
        if (taskManager.removeTask(taskId)) {
            System.out.println("Task removed!");
        } else {
            System.out.println("Task not found!");
        }
    }

    private static void viewUsers() {
        System.out.println("\n--- Registered Users ---");
        taskManager.getAllUsers().forEach(System.out::println);
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Please enter a number: ");
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return value;
    }
}