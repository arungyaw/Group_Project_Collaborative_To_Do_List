# Collaborative To-Do List Application (Python Web App)

A multi-user, web-based collaborative to-do list built with Python. This application focuses on clean separation of concerns, practical CRUD workflows, and a simple UI for managing tasks across users.



---

## Features

### Core Functionality
- **Multi-user support** - multiple users can create and manage tasks
- **Task management (CRUD)** - create, view, update, and delete tasks
- **User assignment** - assign tasks to specific users
- **Status tracking** - PENDING, IN_PROGRESS, COMPLETED
- **Categorization** - WORK, PERSONAL, SHOPPING, URGENT, OTHER
- **Filtering** - view tasks by user, category, and status

### Typical Web Workflow
- Create tasks from a form
- View lists (all tasks, my tasks, filters)
- Update status from the UI
- Delete tasks with confirmation

---

## Tech Stack

- **Language:** Python 3.x
- **Framework:** Flask (typical for lightweight web CRUD apps)
- **Templates:** Jinja2 (Flask default)
- **Data storage:** In-memory (for demo) or SQLite (recommended for persistence)


---

## Getting Started

### Prerequisites
- **Python 3.10+** (recommended)
- `pip` installed
- (Optional) `venv` for virtual environments

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/arungyaw/Group_Project_Collaborative_To_Do_List.git
   cd Group_Project_Collaborative_To_Do_List
   ```

2. **Create and activate a virtual environment (optional)**
   - Windows (PowerShell):
     ```bash
     python -m venv .venv
     .\.venv\Scripts\Activate.ps1
     ```
   - macOS / Linux:
     ```bash
     python3 -m venv .venv
     source .venv/bin/activate
     ```

3. **Install dependencies**
   ```bash
   pip install -r requirements.txt
   ```

---

## Running the App

### Option A: Flask (recommended)

If your entry point is `app.py`:
```bash
flask --app app run
```

If your entry point is `main.py`:
```bash
flask --app main run
```

By default, Flask runs at:
- `http://127.0.0.1:5000`

### Option B: Direct Python execution
```bash
python app.py
```

---

## Configuration

### Environment Variables (common)
- **Windows (PowerShell)**
  ```bash
  $env:FLASK_ENV="development"
  $env:FLASK_DEBUG="1"
  ```
- **macOS / Linux**
  ```bash
  export FLASK_ENV=development
  export FLASK_DEBUG=1
  ```

---

## Project Structure (Typical)

```
python_app/
├── app.py                # Flask app entry point
├── requirements.txt
├── templates/            # HTML templates (Jinja2)
│   ├── index.html
│   ├── tasks.html
│   └── ...
├── static/               # CSS/JS/images
│   ├── styles.css
│   └── ...
└── src/
    ├── models.py         # Task/User models
    ├── routes.py         # Web routes/controllers
    └── storage.py        # In-memory/SQLite storage layer
```

---

## Troubleshooting (Common Errors)

### 1) `ModuleNotFoundError: No module named 'flask'`
**Cause:** Dependencies are not installed in the active environment.

**Fix:**
```bash
pip install -r requirements.txt
```
Also confirm you activated the venv:
- Windows: `.\.venv\Scripts\Activate.ps1`
- macOS/Linux: `source .venv/bin/activate`

---

### 2) `python: command not found` (macOS/Linux)
**Cause:** Your system uses `python3` instead of `python`.

**Fix:**
```bash
python3 --version
python3 -m venv .venv
source .venv/bin/activate
python3 app.py
```

---

### 3) `Address already in use` (Port 5000 busy)
**Cause:** Another process is using port 5000.

**Fix (run on another port):**
```bash
flask --app app run --port 5001
```

---

### 4) Templates not found (`TemplateNotFound: ...`)
**Cause:** Flask cannot locate your `templates/` directory (usually due to incorrect working directory).

**Fix:**
- Run the app from the project root, or
- Ensure templates are in a folder named exactly `templates/` at the expected level.

---

## Future Enhancements
- [ ] SQLite persistence (tasks survive restarts)
- [ ] Authentication (login, sessions, role-based access)
- [ ] Task priorities and due dates
- [ ] Search + sort + pagination
- [ ] Audit log (who changed what and when)
- [ ] REST API endpoints for integration

---

## License
Open source for educational use.

## Contributing
Issues and pull requests are welcome. Keep changes small and well-documented.
