# Collaborative To-Do List Application (Python Web-Based)

This project is the **Python implementation** of a Collaborative To-Do List developed for the *Advanced Programming Languages* group project. The application runs locally as a **web-based application (localhost)** using Flask and provides multi-user task management with safe concurrent access to shared data.

The Python version focuses on dynamic typing, rapid development, and request-level concurrency handling in a web environment.

---

## Features

### Core Functionality
- Multi-user support (add users and select an active user)
- Task creation, update, and removal
- Task assignment to specific users
- Task categorization
- Task status tracking (**pending** and **completed**)
- User-specific task views (“All Tasks” and “My Tasks”)
- Persistent data storage across application restarts
- Thread-safe access to shared task data

### Task Operations
- Add tasks with title, category, assigned user, and optional description
- Mark tasks as completed or reopen them
- Remove tasks from the system
- Filter tasks by user, category, and status
- Track task creation and last update timestamps

---

## Technical Overview

### Application Design
- **Flask Web Application** – Handles HTTP requests and renders the web interface
- **Service Layer** – Centralizes business logic for users and tasks
- **Task Model** – Represents task data with unique IDs and timestamps
- **JSON Storage** – Persists users and tasks in a local file

### Concurrency Handling
- All reads and writes to the JSON data file are protected using a **re-entrant lock (`RLock`)**
- This prevents race conditions when multiple users interact with the application at the same time
- Write operations are serialized to ensure data consistency

### Data Representation
```
ToDoService
├── JSON Storage (users, tasks, next_task_id)
├── RLock (thread synchronization)
└── Task list (in-memory representation)

Task
├── task_id
├── title
├── category
├── assigned_to
├── description (optional)
├── status (pending / completed)
├── created_at
└── updated_at
```

---

## Getting Started

### Prerequisites
- Python 3.x
- Flask
- Web browser

### Installation and Execution

1. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```

2. Run the application:
   ```bash
   python app.py
   ```

3. Open a browser and navigate to:
   ```
   http://127.0.0.1:5000
   ```

---

## File Structure

```
.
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

## Usage

### User Management
- Add new users through the web interface
- Select an active user to view user-specific tasks

### Task Management
- Create tasks with required fields (title, category, assigned user)
- Update task status between pending and completed
- Remove tasks when no longer needed

### Views and Filtering
- View all tasks in the system
- View only tasks assigned to the active user
- Filter tasks by category
- Filter tasks by status

---

## Data Persistence

All application data is stored locally in:
```
data/todo_data.json
```

This file persists:
- User accounts
- Task data and metadata
- Auto-incrementing task ID counter

Data remains available across application restarts unless the file is deleted.

---

## Thread Safety

- Read operations (viewing and filtering tasks) are safely handled
- Write operations (adding, updating, removing tasks and users) are synchronized using a lock
- This ensures consistent behavior during concurrent access in a web environment

---

## Notes

- Task IDs may not start at 1 if the application has been run previously
- To reset the application state, delete `data/todo_data.json` and restart the app
- This application is intended for **academic demonstration purposes**

---

## License

Academic use only.
