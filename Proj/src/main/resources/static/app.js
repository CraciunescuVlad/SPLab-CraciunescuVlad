const API = "/api";

// ---------- helpers ----------

function esc(value) {
    return String(value ?? "").replace(/[&<>"']/g, c =>
        ({"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"}[c]));
}

async function api(method, url, body) {
    const response = await fetch(API + url, {
        method,
        headers: body ? {"Content-Type": "application/json"} : {},
        body: body ? JSON.stringify(body) : undefined
    });
    if (!response.ok) {
        let message = response.statusText;
        try { message = (await response.json()).error || message; } catch (e) { /* ignore */ }
        throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
}

function toast(message, isError = false) {
    const el = document.getElementById("toast");
    el.textContent = message;
    el.className = "show" + (isError ? " error" : "");
    clearTimeout(el._timer);
    el._timer = setTimeout(() => el.className = "", 2500);
}

function formData(form) {
    const data = Object.fromEntries(new FormData(form));
    for (const key of ["studyMinutes", "difficulty"]) {
        if (key in data) data[key] = data[key] === "" ? null : Number(data[key]);
    }
    return data;
}

const formatTime = minutes => `${Math.floor(minutes / 60)}h ${minutes % 60}m`;
const stars = d => "★".repeat(d) + "☆".repeat(5 - d);

// ---------- <view> : tree ----------

const expanded = new Set();

async function loadTree() {
    const tree = document.getElementById("tree");
    try {
        const semesters = await api("GET", "/semesters");
        tree.innerHTML = semesters.length
            ? `<ul class="tree root">${semesters.map(renderSemester).join("")}</ul>`
            : `<p class="muted">Niciun semestru inca. Adauga unul mai sus.</p>`;
    } catch (e) {
        tree.innerHTML = `<p class="muted">Eroare: ${esc(e.message)}</p>`;
    }
}

function toggleButton(key) {
    return `<button class="small ghost" onclick="toggle('${key}')">${expanded.has(key) ? "−" : "+"}</button>`;
}

function renderSemester(s) {
    const key = "s" + s.id;
    return `<li>
        <div class="node">
            ${toggleButton(key)}
            <span class="tag semester">semestru</span>
            <span class="label" onclick="showSemester(${s.id})">${esc(s.name)}</span>
            <span class="meta">${s.courses.length} cursuri</span>
            <button class="small danger" onclick="removeNode('semesters', ${s.id})">x</button>
        </div>
        <div class="${expanded.has(key) ? "" : "hidden"}">
            <ul class="tree">${s.courses.map(renderCourse).join("")}</ul>
            <form class="inline-form" onsubmit="addCourse(event, ${s.id})">
                <input name="name" placeholder="Curs nou" required>
                <input name="professor" placeholder="Profesor">
                <button class="small">+ Curs</button>
            </form>
        </div>
    </li>`;
}

function renderCourse(c) {
    const key = "c" + c.id;
    const minutes = c.lessons.reduce((sum, l) => sum + l.studyMinutes, 0);
    return `<li>
        <div class="node">
            ${toggleButton(key)}
            <span class="tag course">curs</span>
            <span class="label" onclick="showCourse(${c.id})">${esc(c.name)}</span>
            <span class="meta">${c.lessons.length} lectii · ${formatTime(minutes)}</span>
            <button class="small danger" onclick="removeNode('courses', ${c.id})">x</button>
        </div>
        <div class="${expanded.has(key) ? "" : "hidden"}">
            <ul class="tree">${c.lessons.map(renderLesson).join("")}</ul>
            <form class="inline-form" onsubmit="addLesson(event, ${c.id})">
                <input name="title" placeholder="Lectie noua" required>
                <input name="studyMinutes" type="number" min="0" placeholder="Minute">
                <input name="difficulty" type="number" min="1" max="5" placeholder="Dificultate 1-5">
                <input name="imageUrl" placeholder="URL imagine (optional)">
                <textarea name="note" placeholder="Notite"></textarea>
                <button class="small">+ Lectie</button>
            </form>
        </div>
    </li>`;
}

function renderLesson(l) {
    return `<li>
        <div class="node">
            <span class="tag lesson">lectie</span>
            <span class="label" onclick="showLesson(${l.id})">${esc(l.title)}</span>
            <span class="meta">${l.studyMinutes} min · <span class="difficulty">${stars(l.difficulty)}</span></span>
            <button class="small danger" onclick="removeNode('lessons', ${l.id})">x</button>
        </div>
    </li>`;
}

function toggle(key) {
    expanded.has(key) ? expanded.delete(key) : expanded.add(key);
    loadTree();
}

// ---------- <add> ----------

document.getElementById("semesterForm").addEventListener("submit", async event => {
    event.preventDefault();
    try {
        await api("POST", "/semesters", formData(event.target));
        event.target.reset();
        toast("Semestru adaugat");
        loadTree();
    } catch (e) { toast(e.message, true); }
});

async function addCourse(event, semesterId) {
    event.preventDefault();
    try {
        await api("POST", `/semesters/${semesterId}/courses`, formData(event.target));
        expanded.add("s" + semesterId);
        toast("Curs adaugat");
        loadTree();
    } catch (e) { toast(e.message, true); }
}

async function addLesson(event, courseId) {
    event.preventDefault();
    try {
        await api("POST", `/courses/${courseId}/lessons`, formData(event.target));
        expanded.add("c" + courseId);
        toast("Lectie adaugata");
        loadTree();
    } catch (e) { toast(e.message, true); }
}

async function removeNode(kind, id) {
    if (!confirm("Stergi acest element si tot ce contine?")) return;
    try {
        await api("DELETE", `/${kind}/${id}`);
        toast("Sters");
        setDetail("Detalii", `<p class="muted">Alege un element din arbore.</p>`);
        loadTree();
    } catch (e) { toast(e.message, true); }
}

// ---------- <summary> + details ----------

function setDetail(title, html) {
    document.getElementById("detailTitle").textContent = title;
    document.getElementById("detail").innerHTML = html;
}

function statsHtml(s) {
    return `<div class="stats">
        ${s.type === "semester" ? stat(s.courseCount, "cursuri") : ""}
        ${stat(s.lessonCount, "lectii")}
        ${stat(esc(s.totalTime), "timp total de studiu")}
        ${stat(s.averageDifficulty.toFixed(2), "dificultate medie")}
        ${stat(esc(s.hardestLesson ?? "-"), "cea mai grea lectie")}
    </div>`;
}

const stat = (value, name) => `<div class="stat"><div class="value">${value}</div><div class="name">${name}</div></div>`;

async function showSemester(id) {
    try {
        const [semester, summary] = await Promise.all([
            api("GET", `/semesters/${id}`), api("GET", `/semesters/${id}/summary`)]);
        const max = Math.max(1, ...summary.courses.map(c => c.totalMinutes));
        setDetail("Sumar semestru: " + semester.name, `
            ${semester.description ? `<p>${esc(semester.description)}</p>` : ""}
            ${statsHtml(summary)}
            <table>
                <tr><th>Curs</th><th>Lectii</th><th>Timp</th><th style="width:35%"></th></tr>
                ${summary.courses.map(c => `<tr>
                    <td><span class="label" onclick="showCourse(${c.id})">${esc(c.name)}</span></td>
                    <td>${c.lessonCount}</td><td>${esc(c.totalTime)}</td>
                    <td><div class="bar" style="width:${c.totalMinutes / max * 100}%"></div></td>
                </tr>`).join("")}
            </table>`);
    } catch (e) { toast(e.message, true); }
}

async function showCourse(id) {
    try {
        const [course, summary] = await Promise.all([
            api("GET", `/courses/${id}`), api("GET", `/courses/${id}/summary`)]);
        setDetail("Sumar curs: " + course.name, `
            ${course.professor ? `<p>Profesor: <b>${esc(course.professor)}</b></p>` : ""}
            ${statsHtml(summary)}
            <table>
                <tr><th>Lectie</th><th>Minute</th><th>Dificultate</th></tr>
                ${course.lessons.map(l => `<tr>
                    <td><span class="label" onclick="showLesson(${l.id})">${esc(l.title)}</span></td>
                    <td>${l.studyMinutes}</td><td class="difficulty">${stars(l.difficulty)}</td>
                </tr>`).join("")}
            </table>`);
    } catch (e) { toast(e.message, true); }
}

async function showLesson(id) {
    try {
        const l = await api("GET", `/lessons/${id}`);
        setDetail("Lectie: " + l.title, `
            <div class="stats">
                ${stat(l.studyMinutes + " min", "timp de studiu")}
                ${stat(`<span class="difficulty">${stars(l.difficulty)}</span>`, "dificultate")}
            </div>
            <h3>Notite</h3>
            <div class="note">${l.note ? esc(l.note) : '<span class="muted">Fara notite</span>'}</div>
            ${l.imageUrl ? `<img class="lesson-img" src="${esc(l.imageUrl)}" alt="${esc(l.title)}">` : ""}`);
    } catch (e) { toast(e.message, true); }
}

loadTree();
