from __future__ import annotations

from dataclasses import dataclass, asdict
from datetime import datetime
from typing import Dict, Any


@dataclass(frozen=True)
class User:
    """
    User entity
    Design note:
    - Using an immutable (frozen) dataclass reduces accidental mutation bugs.
    - For this assignment, identity is simply the username.
    """
    username: str


@dataclass
class Task:
    """
    Task entity
    Design note:
    - A task is intentionally mutable because its status changes over time.
    - Timestamps are stored as ISO-8601 UTC strings to avoid timezone ambiguity.
    """
    task_id: int
    title: str
    category: str
    assigned_to: str
    description: str = ""
    status: str = "pending"   # required: pending/completed
    created_at: str = ""
    updated_at: str = ""

    def to_dict(self) -> Dict[str, Any]:
        return asdict(self)

    @staticmethod
    def now_iso() -> str:
        return datetime.utcnow().isoformat(timespec="seconds") + "Z"

    @classmethod
    def from_dict(cls, d: Dict[str, Any]) -> "Task":
        return cls(
            task_id=int(d["task_id"]),
            title=str(d["title"]),
            category=str(d["category"]),
            assigned_to=str(d["assigned_to"]),
            description=str(d.get("description", "")),
            status=str(d.get("status", "pending")),
            created_at=str(d.get("created_at", "")),
            updated_at=str(d.get("updated_at", "")),
        )

    def mark_completed(self) -> None:
        self.status = "completed"
        self.updated_at = self.now_iso()

    def reopen(self) -> None:
        self.status = "pending"
        self.updated_at = self.now_iso()
