# Collaborative To-Do List Application (Python Web-Based Application)

A thread-safe, multi-user **web-based** task management system built in Python using Flask.  
This application demonstrates dynamic typing, layered application design, concurrent access handling,
and robust task management features through a localhost web interface.

---

## Features

### Core Functionality
- **Multi-user support** – Multiple users can interact with the application through the web UI
- **Task management** – Create, update, delete, and organize tasks
- **User assignment** – Assign tasks to specific users
- **Status tracking** – Track tasks through **PENDING** and **COMPLETED** states
- **Categorization** – Organize tasks using user-defined categories
- **Concurrent access** – Thread-safe operations allow multiple users to interact safely

### Task Operations
- Add new tasks with title, description, category, and assignee
- Update task status (pending ↔ completed)
- Remove tasks from the system
- View tasks filtered by user, category, or status
- Track task creation and modification timestamps

---

## Technical Highlights

### Application Design
- **Task Model** – Encapsulates task data with unique ID generation and timestamp tracking
- **User Model** – Represents system users identified by username
- **Service Layer** – Central coordinator for all task-related business logic
- **Flask Routes** – Handle HTTP requests and connect the web UI to backend logic

### Concurrency Features
- **Re-entrant Lock (`RLock`)** – Ensures thread-safe access to shared JSON data
- **Serialized Write Operations** – Prevents race conditions during concurrent updates
- **Request-Level Concurrency** – Supports overlapping user actions in a web environment

### Data Structures
```
ToDoService
├── JSON Storage (users, tasks, next_task_id)
├── RLock (thread synchronization)
└── In-memory task list

Task
├── task_id (auto-generated)
├── title, description
├── status (PENDING / COMPLETED)
├── category
├── assigned_to
└── created_at, updated_at (timestamps)
```

---

## File Structure

```
collab_todolist_python/
├── app.py                  # Flask application entry point
├── requirements.txt        # Python dependencies
├── README.md               # Project documentation
├── todo_app/
│   ├── __init__.py         # Package marker
│   ├── models.py           # User and Task data models
│   ├── storage.py          # Thread-safe JSON persistence layer
│   └── service.py          # Business logic for users and tasks
├── templates/
│   └── tasks.html          # Web interface template
├── static/
│   └── style.css           # Application styling
└── data/
    └── todo_data.json      # Persistent application data (auto-created)
```

---

## Getting Started

### Prerequisites
- Python 3.x
- Flask
- Web browser

### Installation

1. Clone or download the repository
   ```bash
   git clone https://github.com/arungyaw/Group_Project_Collaborative_To_Do_List.git
   cd Group_Project_Collaborative_To_Do_List
   ```

2. Install dependencies
   ```bash
   pip install -r requirements.txt
   ```

3. Run the application
   ```bash
   python app.py
   ```

4. Open the application in a browser
   ```
   http://127.0.0.1:5000
   ```

---

## Usage

### First Run
On first run, the application initializes with a default user.
Additional users can be added using the web interface.

### User Management
- Add new users through the **Users** section
- Select an active user to enable user-specific task views

### Task Management
- Create tasks with:
  - Title
  - Category
  - Assigned user
  - Optional description
- Update task status using **Complete** or **Reopen**
- Remove tasks when no longer needed

### Filtering and Views
- View all tasks in the system
- View tasks assigned to the active user (“My Tasks”)
- Filter tasks by category
- Filter tasks by status (pending or completed)

---

## Example Workflow

**Adding a Task:**
1. Select an active user
2. Enter task details in the Add Task form
3. Submit the form to create the task

**Updating Task Status:**
1. Locate the task in the task list
2. Click **Complete** to mark it completed
3. Click **Reopen** to move it back to pending

**Filtering Tasks:**
- Use the filter panel to narrow tasks by user, category, or status

---

## Data Persistence

All application data is stored in a local JSON file:
```
data/todo_data.json
```

This file persists:
- Registered users
- Tasks and metadata
- Auto-incrementing task ID counter

Data remains available across application restarts unless the file is deleted.

---

## Thread Safety

### Read Operations
- Viewing tasks
- Filtering tasks
- Listing users

### Write Operations
- Adding users
- Adding tasks
- Updating task status
- Removing tasks

All write operations are synchronized using a lock to prevent data corruption.

---

## Learning Objectives

This project demonstrates:
- Python web application design using Flask
- Safe shared-state access using locks
- File-based data persistence
- Dynamic typing and rapid development
- Separation of concerns via layered architecture
- Practical concurrency handling in a web environment

---

## Requirements

- **Python Version**: 3.x
- **Execution Environment**: Localhost
- **Dependencies**: Flask only

---

## License

Academic use only.
