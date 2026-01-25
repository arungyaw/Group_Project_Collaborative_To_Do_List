# Collaborative To-Do List Application

A thread-safe, multi-user command-line task management system built in Java. This application demonstrates object-oriented programming principles, concurrent access handling, and robust task management features.

## Features

### Core Functionality
- **Multi-user support** - Multiple users can work simultaneously
- **Task management** - Create, update, delete, and organize tasks
- **User assignment** - Assign tasks to specific users
- **Status tracking** - Track tasks through PENDING, IN_PROGRESS, and COMPLETED states
- **Categorization** - Organize tasks by WORK, PERSONAL, SHOPPING, URGENT, or OTHER
- **Concurrent access** - Thread-safe operations allow multiple users to interact simultaneously

### Task Operations
- Add new tasks with title, description, category, and assignee
- Update task status in real-time
- Remove tasks from the system
- Reassign tasks to different users
- View tasks filtered by user, category, or status
- Track task creation and modification timestamps

## Technical Highlights

### Object-Oriented Design
- **Task Class** - Encapsulates task data with automatic ID generation and timestamp tracking
- **User Class** - Manages user information with proper equality implementation
- **TaskManager Class** - Central coordinator for all task operations
- **UserSession Class** - Runnable implementation for simulating concurrent users

### Concurrency Features
- **ConcurrentHashMap** - Thread-safe storage for tasks and users
- **ReadWriteLock** - Allows multiple simultaneous readers while ensuring exclusive write access
- **ExecutorService** - Manages thread pool for concurrent user sessions
- **Race condition prevention** - Proper locking mechanisms prevent data corruption

### Data Structures
```
TaskManager
├── ConcurrentHashMap<Integer, Task> - Stores all tasks
├── ConcurrentHashMap<String, User> - Stores all users
└── ReadWriteLock - Controls concurrent access

Task
├── id (auto-generated)
├── title, description
├── status (PENDING/IN_PROGRESS/COMPLETED)
├── category (WORK/PERSONAL/SHOPPING/URGENT/OTHER)
├── assignedTo, createdBy
└── createdAt, updatedAt (timestamps)
```

## Getting Started

### Prerequisites
- Java Development Kit (JDK) 11 or higher
- A Java IDE or text editor (VS Code, IntelliJ IDEA, Eclipse)

### Installation

1. **Clone or download this repository**
   ```bash
   git clone https://github.com/arungyaw/Group_Project_Collaborative_To_Do_List
   cd collaborative-todo
   ```

2. **Compile the program**
   ```bash
   javac toDo.java
   ```

3. **Run the application**
   ```bash
   java toDo
   ```

## Usage

### First Run
When you start the application, it will:
1. Demonstrate concurrent access with 3 simulated users (alice, bob, charlie)
2. Enter interactive mode where you can manage tasks

### Interactive Menu

```
=== Menu (User: alice) ===
1. Add Task
2. View My Tasks
3. View All Tasks
4. Update Task Status
5. Remove Task
6. View Tasks by Category
7. View Tasks by Status
8. View Users
9. Logout
0. Exit
```

### Example Usage

**Adding a Task:**
```
Enter choice: 1
Title: Complete project documentation
Description: Write comprehensive README and documentation
Category: WORK
Assign to (username): alice
Task created: [ID: 1] Complete project documentation | Status: PENDING | Category: WORK...
```

**Updating Task Status:**
```
Enter choice: 4
Task ID: 1
Current task: [ID: 1] Complete project documentation | Status: PENDING...
Status options: [PENDING, IN_PROGRESS, COMPLETED]
New status: COMPLETED
Task updated!
```

**Viewing Tasks by Status:**
```
Enter choice: 7
Status: [PENDING, IN_PROGRESS, COMPLETED]
Status: COMPLETED

--- COMPLETED Tasks ---
[ID: 1] Complete project documentation | Status: COMPLETED | Category: WORK...
```

### User Management

**Login with existing user:**
```
Enter username (or 'new' to register): alice
Logged in as: alice
```

**Register new user:**
```
Enter username (or 'new' to register): new
New username: david
Email: david@example.com
User registered!
Logged in as: david
```

## Code Structure

### Main Components

**CollaborativeToDoApp.java** - Main application class
- Handles user interface and menu system
- Manages user sessions and login
- Coordinates all user interactions

**TaskManager.java** - Core business logic
- Thread-safe task operations
- User registration and management
- Task filtering and querying

**Task.java** - Task entity
- Encapsulates task data
- Auto-generates unique IDs
- Tracks creation and modification times

**User.java** - User entity
- Stores user information
- Implements proper equality for collections

**UserSession.java** - Concurrent user simulation
- Implements Runnable for threading
- Simulates realistic user behavior
- Demonstrates concurrent access patterns

### Enums

**TaskStatus**
- PENDING - Task not yet started
- IN_PROGRESS - Task currently being worked on
- COMPLETED - Task finished

**TaskCategory**
- WORK - Work-related tasks
- PERSONAL - Personal tasks
- SHOPPING - Shopping lists
- URGENT - High-priority tasks
- OTHER - Miscellaneous tasks

## Concurrency Demonstration

The application includes a built-in demonstration of concurrent access:

```java
// Three users operate simultaneously
ExecutorService executor = Executors.newFixedThreadPool(3);
executor.submit(new UserSession(taskManager, "alice"));
executor.submit(new UserSession(taskManager, "bob"));
executor.submit(new UserSession(taskManager, "charlie"));
```

Each user session:
- Creates tasks
- Updates task statuses
- Views personal and system-wide tasks
- All operations are thread-safe

## Thread Safety

### Read Operations
Multiple users can read data simultaneously:
- View tasks
- Get task details
- List users

### Write Operations
Write operations are exclusive:
- Add task (only one user at a time)
- Update task status
- Delete task
- Reassign task

### Locking Strategy
```java
ReadWriteLock lock = new ReentrantReadWriteLock();

// Read operations
lock.readLock().lock();
try {
    // Multiple readers allowed
} finally {
    lock.readLock().unlock();
}

// Write operations
lock.writeLock().lock();
try {
    // Exclusive access
} finally {
    lock.writeLock().unlock();
}
```

## Future Enhancements

Potential features for expansion:
- [ ] Task priorities (HIGH, MEDIUM, LOW)
- [ ] Due dates and reminders
- [ ] Subtasks and task dependencies
- [ ] File persistence (save/load from database)
- [ ] GUI interface (JavaFX or Swing)
- [ ] Task comments and collaboration
- [ ] Email notifications
- [ ] Search functionality
- [ ] Task history and audit log
- [ ] Export to CSV/JSON

## Learning Objectives

This project demonstrates:
- **OOP Principles** - Encapsulation, abstraction, inheritance
- **Thread Safety** - Concurrent access patterns and synchronization
- **Design Patterns** - Singleton-like TaskManager, Factory pattern for IDs
- **Collections Framework** - ConcurrentHashMap, List, Stream API
- **Java 8+ Features** - Lambda expressions, streams, method references
- **Error Handling** - Try-catch blocks, proper resource management
- **User Input Handling** - Scanner usage, input validation
- **Time Management** - LocalDateTime for timestamps

## Requirements

- **Java Version**: 11 or higher (uses `List.toList()` from Java 16, can be changed to `.collect(Collectors.toList())` for Java 11)
- **Memory**: Minimal (all data stored in memory)
- **Dependencies**: None (uses only Java standard library)

## License

This project is open source and available for educational purposes.

## Contributing

Contributions are welcome! Feel free to:
- Report bugs
- Suggest new features
- Submit pull requests
- Improve documentation
