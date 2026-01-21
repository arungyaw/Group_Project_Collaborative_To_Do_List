# Collaborative To-Do List – Python Application

This project is the **Python implementation** of a **Collaborative To-Do List** developed for the Advanced Programming Languages group project. The application runs locally as a web application using Flask and supports multiple users managing shared tasks.

## Features
- Multiple users
- Add, remove, and update tasks
- Task categorization
- Task status tracking (pending and completed)
- User-specific task views
- Persistent JSON-based data storage
- Concurrency-safe access to shared data

## Technology
- Python 3
- Flask
- JSON file storage

## Running the Application
1. (Optional) Create and activate a virtual environment  
   `python -m venv .venv`  
   `.venv\Scripts\activate`

2. Install dependencies  
   `pip install -r requirements.txt`

3. Start the application  
   `python app.py`

4. Open a browser and navigate to  
   `http://127.0.0.1:5000`

## Usage Overview
Users can be added and selected as the active user. Tasks can be created with a title, category, and assigned user, then marked as completed, reopened, or removed. Filters allow viewing tasks by user, category, and status.

## Concurrency Handling
All reads and writes to the JSON data file are protected using a re-entrant lock (RLock) to prevent race conditions when multiple users access or modify tasks concurrently.

## Notes
Task IDs may not start at 1 if the application has been run previously. To reset application data, delete the JSON data file and restart the app.

## License
Academic use only.
