const API = "/api";

const state = {
    semesters: [],
    selectedId: Number(localStorage.getItem("selectedSemester")) || null
};

// ================= helpers =================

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
        let message = "Serverul a răspuns cu " + response.status;
        try { message = (await response.json()).error || message; } catch (e) { /* fara corp JSON */ }
        throw new Error(message);
    }
    return response.status === 204 ? null : response.json();
}

function toast(message, isError = false) {
    const el = document.getElementById("toast");
    el.textContent = message;
    el.className = "show" + (isError ? " error" : "");
    clearTimeout(el._timer);
    el._timer = setTimeout(() => el.className = "", 2600);
}

const formatTime = minutes => {
    const h = Math.floor(minutes / 60), m = minutes % 60;
    return h ? (m ? `${h}h ${m}m` : `${h}h`) : `${m}m`;
};

const plural = (n, one, many) => `${n} ${n === 1 ? one : many}`;

const hl = level => `var(--hl-${Math.min(5, Math.max(1, Math.round(level || 1)))})`;

function dots(difficulty) {
    let html = `<span class="dots" aria-label="Dificultate ${difficulty} din 5">`;
    for (let i = 1; i <= 5; i++) {
        html += `<span class="dot" style="${i <= difficulty ? `background:${hl(difficulty)}` : ""}"></span>`;
    }
    return html + "</span>";
}

// ================= <view> =================

async function load() {
    try {
        state.semesters = await api("GET", "/semesters");
        if (!state.semesters.some(s => s.id === state.selectedId)) {
            state.selectedId = state.semesters[0]?.id ?? null;
        }
        renderSidebar();
        await renderMain();
    } catch (e) {
        document.getElementById("main").innerHTML =
            `<div class="empty"><h1>Nu pot încărca datele</h1><p>${esc(e.message)}. Verifică dacă serverul rulează și reîncarcă pagina.</p></div>`;
    }
}

function selectSemester(id) {
    state.selectedId = id;
    localStorage.setItem("selectedSemester", id);
    renderSidebar();
    renderMain();
}

function renderSidebar() {
    document.getElementById("semesterList").innerHTML = state.semesters.map(s => `
        <button class="semester-link" aria-current="${s.id === state.selectedId}" onclick="selectSemester(${s.id})">
            <span>${esc(s.name)}</span>
            <span class="count">${s.courses.length}</span>
        </button>`).join("");
}

async function renderMain() {
    const main = document.getElementById("main");
    const semester = state.semesters.find(s => s.id === state.selectedId);

    if (!semester) {
        main.innerHTML = `
            <div class="empty">
                <p class="eyebrow">Începe aici</p>
                <h1>Ce înveți semestrul ăsta?</h1>
                <p>Adaugă un semestru, apoi cursurile și lecțiile lui. Vezi imediat cât timp de studiu ai de acoperit și ce lecții sunt cele mai grele.</p>
                <button class="btn btn-ink" onclick="openSemesterForm()">+ Adaugă primul semestru</button>
            </div>`;
        return;
    }

    // <summary>
    const summary = await api("GET", `/semesters/${semester.id}/summary`);
    const courseStats = Object.fromEntries(summary.courses.map(c => [c.id, c]));

    main.innerHTML = `
        <header class="semester-head">
            <div>
                <p class="eyebrow">Semestru</p>
                <h1 class="semester-title"><span class="highlight">${esc(semester.name)}</span></h1>
                ${semester.description ? `<p class="semester-desc">${esc(semester.description)}</p>` : ""}
            </div>
            <div class="head-actions">
                <button class="btn btn-danger btn-small" data-name="${esc(semester.name)}" onclick="removeNode('semesters', ${semester.id}, 'semestrul', this.dataset.name)">Șterge semestrul</button>
            </div>
        </header>

        <section class="summary-line" aria-label="Sumar semestru">
            ${summaryItem(formatTime(summary.totalMinutes), "de studiat în total")}
            ${summaryItem(summary.courseCount, summary.courseCount === 1 ? "curs" : "cursuri")}
            ${summaryItem(summary.lessonCount, summary.lessonCount === 1 ? "lecție" : "lecții")}
            ${summaryItem(summary.lessonCount ? summary.averageDifficulty.toFixed(1) + " / 5" : "–", "dificultate medie")}
            ${summaryItem(esc(summary.hardestLesson ?? "–"), "cea mai grea lecție")}
        </section>

        <section class="courses">
            ${semester.courses.map((c, i) => renderCourse(c, courseStats[c.id], summary.totalMinutes, i)).join("")}
            <button class="add-card" onclick="openCourseForm(${semester.id})">+ Adaugă un curs</button>
        </section>`;
}

const summaryItem = (value, label) =>
    `<div class="summary-item"><span class="value">${value}</span><span class="label">${label}</span></div>`;

function renderCourse(course, stats, semesterMinutes, index) {
    const share = semesterMinutes ? stats.totalMinutes / semesterMinutes * 100 : 0;
    const lessons = course.lessons.length
        ? `<ul class="lessons">${course.lessons.map(l => `
            <li>
                <button class="lesson-row" onclick="openLesson(${l.id})">
                    <span class="lesson-title">${esc(l.title)}</span>
                    ${dots(l.difficulty)}
                    <span class="lesson-min">${formatTime(l.studyMinutes)}</span>
                </button>
            </li>`).join("")}</ul>`
        : `<p class="empty-lessons">Nicio lecție încă. Adaugă prima lecție ca să apară în sumar.</p>`;

    return `
        <article class="course-card" style="animation-delay:${index * 60}ms">
            <div class="course-top">
                <div>
                    <h2 class="course-name">${esc(course.name)}</h2>
                    ${course.professor ? `<div class="course-prof">${esc(course.professor)}</div>` : ""}
                </div>
            </div>
            <div class="time-stroke" title="${Math.round(share)}% din timpul semestrului">
                <div class="track"><div class="ink" style="width:${Math.max(share, 2)}%;background:${hl(stats.averageDifficulty)}"></div></div>
                <span class="time">${formatTime(stats.totalMinutes)}</span>
            </div>
            <div class="course-meta">
                ${plural(stats.lessonCount, "lecție", "lecții")}${stats.lessonCount ? ` · dificultate medie ${stats.averageDifficulty.toFixed(1)}` : ""}
            </div>
            ${lessons}
            <div class="course-actions">
                <button class="btn btn-small" onclick="openLessonForm(${course.id})">+ Lecție</button>
                <button class="btn btn-ghost btn-small" data-name="${esc(course.name)}" onclick="removeNode('courses', ${course.id}, 'cursul', this.dataset.name)">Șterge cursul</button>
            </div>
        </article>`;
}

async function openLesson(id) {
    const drawer = document.getElementById("lessonDrawer");
    try {
        const l = await api("GET", `/lessons/${id}`);
        drawer.innerHTML = `
            <button class="btn btn-ghost btn-small drawer-close" onclick="this.closest('dialog').close()" aria-label="Închide">✕ Închide</button>
            <p class="eyebrow">Lecție</p>
            <h2 id="drawerTitle"><span class="highlight" style="--hl-3:${hl(l.difficulty)}">${esc(l.title)}</span></h2>
            <div class="drawer-stats">
                ${summaryItem(formatTime(l.studyMinutes), "timp de studiu")}
                ${summaryItem(dots(l.difficulty), `dificultate ${l.difficulty} / 5`)}
            </div>
            <h3>Notițe</h3>
            <div class="note">${l.note ? esc(l.note) : "Nicio notiță pentru lecția asta."}</div>
            ${l.imageUrl ? `<h3>Imagine</h3><img class="lesson-img" src="${esc(l.imageUrl)}" alt="Imagine pentru ${esc(l.title)}">` : ""}
            <div class="drawer-footer">
                <button class="btn btn-danger btn-small" data-name="${esc(l.title)}" onclick="removeNode('lessons', ${l.id}, 'lecția', this.dataset.name)">Șterge lecția</button>
            </div>`;
        drawer.showModal();
    } catch (e) { toast(e.message, true); }
}

// ================= <add> =================

const dialog = document.getElementById("formDialog");
let onDialogSubmit = null;

function openForm({title, submitLabel, fields, onSubmit}) {
    document.getElementById("dialogTitle").textContent = title;
    document.getElementById("dialogSubmit").textContent = submitLabel;
    document.getElementById("dialogFields").innerHTML = fields;
    document.getElementById("dialogError").textContent = "";
    onDialogSubmit = onSubmit;
    dialog.showModal();
    dialog.querySelector("input, textarea")?.focus();
}

document.getElementById("dialogCancel").addEventListener("click", () => dialog.close());

document.getElementById("dialogForm").addEventListener("submit", async event => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.target));
    try {
        await onDialogSubmit(data);
        dialog.close();
    } catch (e) {
        document.getElementById("dialogError").textContent = e.message;
    }
});

const field = (name, label, attrs = "", hint = "") => `
    <div class="field">
        <label for="f-${name}">${label}</label>
        <input id="f-${name}" name="${name}" ${attrs}>
        ${hint ? `<span class="hint">${hint}</span>` : ""}
    </div>`;

function openSemesterForm() {
    openForm({
        title: "Semestru nou",
        submitLabel: "Adaugă semestrul",
        fields: field("name", "Nume", 'required placeholder="ex: Anul 3 – Semestrul 1"')
            + field("description", "Descriere", 'placeholder="opțional"'),
        onSubmit: async data => {
            const created = await api("POST", "/semesters", data);
            state.selectedId = created.id;
            localStorage.setItem("selectedSemester", created.id);
            toast("Semestru adăugat");
            await load();
        }
    });
}

function openCourseForm(semesterId) {
    openForm({
        title: "Curs nou",
        submitLabel: "Adaugă cursul",
        fields: field("name", "Nume curs", 'required placeholder="ex: Șabloane de Proiectare"')
            + field("professor", "Profesor", 'placeholder="opțional"'),
        onSubmit: async data => {
            await api("POST", `/semesters/${semesterId}/courses`, data);
            toast("Curs adăugat");
            await load();
        }
    });
}

function openLessonForm(courseId) {
    const difficulty = [1, 2, 3, 4, 5].map(d => `
        <label style="background:${hl(d)}">
            <input type="radio" name="difficulty" value="${d}" ${d === 3 ? "checked" : ""}><span>${d}</span>
        </label>`).join("");

    openForm({
        title: "Lecție nouă",
        submitLabel: "Adaugă lecția",
        fields: field("title", "Titlu", 'required placeholder="ex: Visitor"')
            + `<div class="field">
                   <label for="f-studyMinutes">Timp de studiu (minute)</label>
                   <input id="f-studyMinutes" name="studyMinutes" type="number" min="0" value="60" required>
                   <div class="chips">${[30, 45, 60, 90, 120].map(m =>
                       `<button type="button" class="chip" onclick="document.getElementById('f-studyMinutes').value=${m}">${formatTime(m)}</button>`).join("")}
                   </div>
               </div>
               <div class="field">
                   <span class="field-label"><b>Dificultate</b> <span class="hint">1 = ușor, 5 = greu</span></span>
                   <div class="difficulty-picker" role="radiogroup" aria-label="Dificultate">${difficulty}</div>
               </div>
               <div class="field">
                   <label for="f-note">Notițe</label>
                   <textarea id="f-note" name="note" placeholder="Ce trebuie să reții din lecția asta?"></textarea>
               </div>`
            + field("imageUrl", "Link imagine", 'type="url" placeholder="https://… (opțional)"', "O diagramă sau o schemă pentru lecție."),
        onSubmit: async data => {
            await api("POST", `/courses/${courseId}/lessons`, {
                ...data,
                studyMinutes: Number(data.studyMinutes),
                difficulty: Number(data.difficulty)
            });
            toast("Lecție adăugată");
            await load();
        }
    });
}

document.getElementById("newSemesterBtn").addEventListener("click", openSemesterForm);

// ================= delete =================

async function removeNode(kind, id, label, name) {
    const extra = kind === "lessons" ? "" : " și tot ce conține";
    if (!confirm(`Ștergi ${label} „${name}”${extra}? Nu se poate anula.`)) return;
    try {
        await api("DELETE", `/${kind}/${id}`);
        document.getElementById("lessonDrawer").close();
        toast({semesters: "Semestrul a fost șters", courses: "Cursul a fost șters", lessons: "Lecția a fost ștearsă"}[kind]);
        await load();
    } catch (e) { toast(e.message, true); }
}

load();
