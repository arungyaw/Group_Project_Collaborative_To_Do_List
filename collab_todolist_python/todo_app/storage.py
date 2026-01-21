from __future__ import annotations

import json
import os
from threading import RLock
from typing import Dict, Any, List

from todo_app.models import Task


class JsonStorage:
    """
    Thread-safe JSON storage.
    Concurrency rationale:
    - Multiple HTTP requests can overlap in time.
    - Without synchronization, file-backed state can suffer lost updates.
    - An RLock serializes read/write critical sections within this process.
    """

    def __init__(self, filepath: str):
        self.filepath = filepath
        self._lock = RLock()
        self._ensure_file()

    def _ensure_file(self) -> None:
        os.makedirs(os.path.dirname(self.filepath), exist_ok=True)
        if not os.path.exists(self.filepath):
            init_data = {"users": [], "next_task_id": 1, "tasks": []}
            with open(self.filepath, "w", encoding="utf-8") as f:
                json.dump(init_data, f, indent=2)

    def _read_unlocked(self) -> Dict[str, Any]:
        with open(self.filepath, "r", encoding="utf-8") as f:
            return json.load(f)

    def _write_unlocked(self, data: Dict[str, Any]) -> None:
        # Defensive write: temp file then atomic replace.
        tmp = self.filepath + ".tmp"
        with open(tmp, "w", encoding="utf-8") as f:
            json.dump(data, f, indent=2)
        os.replace(tmp, self.filepath)

    def list_users(self) -> List[str]:
        with self._lock:
            data = self._read_unlocked()
            return sorted(set(data.get("users", [])))

    def add_user(self, username: str) -> None:
        with self._lock:
            data = self._read_unlocked()
            users = set(data.get("users", []))
            users.add(username)
            data["users"] = sorted(users)
            self._write_unlocked(data)

    def get_tasks(self) -> List[Task]:
        with self._lock:
            data = self._read_unlocked()
            return [Task.from_dict(t) for t in data.get("tasks", [])]

    def put_tasks(self, tasks: List[Task]) -> None:
        with self._lock:
            data = self._read_unlocked()
            data["tasks"] = [t.to_dict() for t in tasks]
            self._write_unlocked(data)

    def next_task_id(self) -> int:
        with self._lock:
            data = self._read_unlocked()
            nid = int(data.get("next_task_id", 1))
            data["next_task_id"] = nid + 1
            self._write_unlocked(data)
            return nid
