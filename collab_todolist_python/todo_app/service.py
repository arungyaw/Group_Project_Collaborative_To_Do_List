from __future__ import annotations

from typing import List, Optional

from todo_app.models import Task
from todo_app.storage import JsonStorage


class ToDoService:
    """
    Service layer for core application behaviors.
    This layer makes the app easier to mirror in the second language because the
    HTTP layer is thin and the business rules live here.
    """

    def __init__(self, data_dir: str = "data"):
        self.storage = JsonStorage(filepath=f"{data_dir}/todo_data.json")
        self.current_user: Optional[str] = None

    # -------- Users --------
    def list_users(self) -> List[str]:
        return self.storage.list_users()

    def add_user(self, username: str) -> str:
        username = username.strip()
        if not username:
            raise ValueError("Username cannot be empty.")
        self.storage.add_user(username)
        return f"User added: {username}"

    def select_user(self, username: str) -> str:
        username = username.strip()
        if username not in self.storage.list_users():
            raise ValueError(f"User not found: {username}")
        self.current_user = username
        return f"Selected user: {username}"

    # -------- Tasks --------
    def add_task(self, title: str, category: str, assigned_to: str, description: str = "") -> str:
        title = title.strip()
        category = category.strip()
        assigned_to = assigned_to.strip()
        description = description.strip()

        if not title:
            raise ValueError("Task title cannot be empty.")
        if not category:
            raise ValueError("Category cannot be empty.")
        if not assigned_to:
            raise ValueError("Assigned user cannot be empty.")
        if assigned_to not in self.storage.list_users():
            raise ValueError(f"Assigned user does not exist: {assigned_to}")

        task_id = self.storage.next_task_id()
        now = Task.now_iso()

        task = Task(
            task_id=task_id,
            title=title,
            category=category,
            assigned_to=assigned_to,
            description=description,
            status="pending",
            created_at=now,
            updated_at=now,
        )

        tasks = self.storage.get_tasks()
        tasks.append(task)
        self.storage.put_tasks(tasks)

        return f"Task added (id={task_id})."

    def list_tasks_structured(
        self,
        view: str = "all",            # all|mine
        user: Optional[str] = None,
        category: Optional[str] = None,
        status: Optional[str] = None  # pending|completed
    ) -> List[Task]:
        tasks = self.storage.get_tasks()

        # User-specific view requirement.
        if view == "mine":
            if not self.current_user:
                raise ValueError("No active user selected.")
            tasks = [t for t in tasks if t.assigned_to == self.current_user]

        if user:
            tasks = [t for t in tasks if t.assigned_to == user]

        # Categorization requirement.
        if category:
            tasks = [t for t in tasks if t.category.lower() == category.lower()]

        # Status tracking requirement.
        if status:
            if status not in {"pending", "completed"}:
                raise ValueError("Status must be 'pending' or 'completed'.")
            tasks = [t for t in tasks if t.status == status]

        return sorted(tasks, key=lambda x: x.task_id)

    def complete_task(self, task_id: int) -> str:
        tasks = self.storage.get_tasks()
        for t in tasks:
            if t.task_id == task_id:
                t.mark_completed()
                self.storage.put_tasks(tasks)
                return f"Task {task_id} marked completed."
        raise ValueError(f"Task not found: {task_id}")

    def reopen_task(self, task_id: int) -> str:
        tasks = self.storage.get_tasks()
        for t in tasks:
            if t.task_id == task_id:
                t.reopen()
                self.storage.put_tasks(tasks)
                return f"Task {task_id} reopened."
        raise ValueError(f"Task not found: {task_id}")

    def remove_task(self, task_id: int) -> str:
        tasks = self.storage.get_tasks()
        new_tasks = [t for t in tasks if t.task_id != task_id]
        if len(new_tasks) == len(tasks):
            raise ValueError(f"Task not found: {task_id}")
        self.storage.put_tasks(new_tasks)
        return f"Task {task_id} removed."
