from __future__ import annotations

from flask import Flask, render_template, request, redirect, url_for, flash
from todo_app.service import ToDoService

app = Flask(__name__)
app.secret_key = "dev-only-secret"

svc = ToDoService(data_dir="data")

# Ensure a usable first-run state.
if not svc.list_users():
    svc.add_user("default")
svc.select_user("default")


@app.get("/")
def tasks_page():
    users = svc.list_users()
    current = svc.current_user

    view = request.args.get("view", "all")            # all|mine
    user = request.args.get("user") or None
    category = request.args.get("category") or None
    status = request.args.get("status") or None      # pending|completed

    try:
        tasks = svc.list_tasks_structured(view=view, user=user, category=category, status=status)
    except Exception as e:
        flash(str(e), "error")
        tasks = []

    return render_template(
        "tasks.html",
        users=users,
        current_user=current,
        tasks=tasks,
        filters={"view": view, "user": user, "category": category, "status": status},
    )


@app.post("/users/add")
def add_user():
    username = request.form.get("username", "").strip()
    try:
        flash(svc.add_user(username), "success")
    except Exception as e:
        flash(str(e), "error")
    return redirect(url_for("tasks_page"))


@app.post("/users/select")
def select_user():
    username = request.form.get("username", "").strip()
    try:
        flash(svc.select_user(username), "success")
    except Exception as e:
        flash(str(e), "error")
    return redirect(url_for("tasks_page"))


@app.post("/tasks/add")
def add_task():
    title = request.form.get("title", "")
    category = request.form.get("category", "")
    assigned_to = request.form.get("assigned_to", "")
    description = request.form.get("description", "")

    try:
        flash(svc.add_task(title=title, category=category, assigned_to=assigned_to, description=description), "success")
    except Exception as e:
        flash(str(e), "error")

    return redirect(url_for("tasks_page"))


@app.post("/tasks/complete")
def complete_task():
    task_id = int(request.form.get("task_id", "0"))
    try:
        flash(svc.complete_task(task_id), "success")
    except Exception as e:
        flash(str(e), "error")
    return redirect(url_for("tasks_page"))


@app.post("/tasks/reopen")
def reopen_task():
    task_id = int(request.form.get("task_id", "0"))
    try:
        flash(svc.reopen_task(task_id), "success")
    except Exception as e:
        flash(str(e), "error")
    return redirect(url_for("tasks_page"))


@app.post("/tasks/remove")
def remove_task():
    task_id = int(request.form.get("task_id", "0"))
    try:
        flash(svc.remove_task(task_id), "success")
    except Exception as e:
        flash(str(e), "error")
    return redirect(url_for("tasks_page"))


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, debug=True)
