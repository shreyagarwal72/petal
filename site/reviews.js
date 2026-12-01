/* reviews.js — Petal ratings & reviews on Firebase (free Spark plan).
   Reviews live in Firestore at reviews/{uid}; each visitor signs in anonymously
   and can keep one review they can edit or delete. Shared with the Petal Android app. */
import { initializeApp } from "https://www.gstatic.com/firebasejs/10.12.2/firebase-app.js";
import { getAuth, signInAnonymously, onAuthStateChanged } from "https://www.gstatic.com/firebasejs/10.12.2/firebase-auth.js";
import {
  getFirestore, collection, doc, getDoc, setDoc, updateDoc, deleteDoc, query, orderBy, limit,
  getDocs, startAfter, serverTimestamp, getAggregateFromServer, count, average, where
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

const $ = (s, r = document) => r.querySelector(s);
const toast = (m) => {
  let t = document.getElementById("rv-toast");
  if (!t) { t = document.createElement("div"); t.id = "rv-toast"; t.className = "rv-toast"; t.setAttribute("role", "status"); document.body.append(t); }
  t.textContent = m; t.classList.add("is-on"); clearTimeout(t._h); t._h = setTimeout(() => t.classList.remove("is-on"), 2800);
};
const cfg = window.PETAL_FIREBASE || {};
const root = $("#reviews-app");

if (!cfg.apiKey || cfg.apiKey.startsWith("YOUR_")) {
  root.innerHTML = '<p class="rv-empty">Reviews are not set up yet. Add your Firebase config to <code>reviews-config.js</code>.</p>';
} else {
  start();
}

function start() {
  const app = initializeApp(cfg);
  const auth = getAuth(app);
  const db = getFirestore(app);
  const col = collection(db, "reviews");
  const PAGE = 10;
  let user = null, mine = null, cursor = null, rating = 0, filter = 0;

  const form = $("#rv-form"), stars = $("#rv-stars"), nameIn = $("#rv-name"), textIn = $("#rv-text");
  const submit = $("#rv-submit"), del = $("#rv-delete"), list = $("#rv-list"), more = $("#rv-more");
  const counter = $("#rv-count");

  // ---- star picker ----
  stars.innerHTML = [1, 2, 3, 4, 5].map((n) =>
    `<button type="button" role="radio" aria-checked="false" aria-label="${n} star${n > 1 ? "s" : ""}" data-v="${n}">★</button>`).join("");
  const paint = (v) => stars.querySelectorAll("button").forEach((b) => {
    const on = +b.dataset.v <= v; b.classList.toggle("is-on", on); b.setAttribute("aria-checked", +b.dataset.v === v);
  });
  stars.addEventListener("click", (e) => { const b = e.target.closest("button"); if (b) { rating = +b.dataset.v; paint(rating); } });
  stars.addEventListener("mouseover", (e) => { const b = e.target.closest("button"); if (b) paint(+b.dataset.v); });
  stars.addEventListener("mouseleave", () => paint(rating));
  textIn.addEventListener("input", () => { counter.textContent = `${textIn.value.length}/1000`; });

  // ---- summary ----
  async function loadSummary() {
    try {
      const agg = await getAggregateFromServer(col, { n: count(), avg: average("rating") });
      const { n, avg } = agg.data();
      $("#rv-avg").textContent = n ? avg.toFixed(1) : "–";
      $("#rv-avg-stars").style.setProperty("--pct", n ? (avg / 5) * 100 + "%" : "0%");
      $("#rv-total").textContent = `${n} review${n === 1 ? "" : "s"}`;
      const bars = await Promise.all([5, 4, 3, 2, 1].map((s) =>
        getAggregateFromServer(query(col, where("rating", "==", s)), { c: count() }).then((r) => [s, r.data().c])));
      $("#rv-bars").innerHTML = bars.map(([s, c]) =>
        `<button type="button" class="rv-bar${filter === s ? " is-on" : ""}" data-star="${s}" aria-pressed="${filter === s}">
          <span>${s}★</span><span class="rv-bar__track"><span style="width:${n ? (c / n) * 100 : 0}%"></span></span><span>${c}</span></button>`).join("");
    } catch (e) { console.warn(e); }
  }
  $("#rv-bars").addEventListener("click", (e) => {
    const b = e.target.closest("[data-star]"); if (!b) return;
    filter = filter === +b.dataset.star ? 0 : +b.dataset.star; loadSummary(); loadList(true);
  });

  // ---- list ----
  const fmt = (ts) => ts && ts.toDate ? ts.toDate().toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" }) : "";
  function card(id, d) {
    const li = document.createElement("li"); li.className = "rv-card";
    const head = document.createElement("div"); head.className = "rv-card__head";
    const who = document.createElement("strong"); who.textContent = d.name || "Anonymous";
    const meta = document.createElement("span"); meta.className = "rv-card__meta";
    meta.textContent = [d.source === "app" ? "From the app" : "From the web", d.appVersion ? "v" + d.appVersion : "", fmt(d.updatedAt)].filter(Boolean).join(" · ");
    const st = document.createElement("span"); st.className = "rv-card__stars"; st.setAttribute("aria-label", `${d.rating} out of 5`);
    st.textContent = "★".repeat(d.rating) + "☆".repeat(5 - d.rating);
    head.append(who, st, meta);
    li.append(head);
    if (d.text) { const p = document.createElement("p"); p.textContent = d.text; li.append(p); }
    if (user && id === user.uid) li.classList.add("is-mine");
    return li;
  }
  async function loadList(reset) {
    if (reset) { list.innerHTML = ""; cursor = null; }
    more.hidden = true;
    const parts = [col];
    if (filter) parts.push(where("rating", "==", filter));
    parts.push(orderBy("updatedAt", "desc"));
    if (cursor) parts.push(startAfter(cursor));
    parts.push(limit(PAGE));
    try {
      const snap = await getDocs(query(...parts));
      snap.forEach((s) => list.append(card(s.id, s.data())));
      cursor = snap.docs[snap.docs.length - 1] || cursor;
      more.hidden = snap.size < PAGE;
      if (!list.children.length) list.innerHTML = '<li class="rv-empty">No reviews yet. Be the first!</li>';
    } catch (e) {
      console.warn(e);
      // A rating filter + sort needs a composite index; Firestore logs a one-click link to create it.
      list.innerHTML = '<li class="rv-empty">Could not load reviews right now.</li>';
    }
  }
  more.addEventListener("click", () => loadList(false));

  // ---- my review ----
  async function loadMine() {
    const s = await getDoc(doc(col, user.uid));
    mine = s.exists() ? s.data() : null;
    if (mine) {
      rating = mine.rating; paint(rating); nameIn.value = mine.name; textIn.value = mine.text;
      submit.lastElementChild.textContent = "Update review"; del.hidden = false;
      $("#rv-form-title").textContent = "Your review";
    } else {
      submit.lastElementChild.textContent = "Post review"; del.hidden = true;
      $("#rv-form-title").textContent = "Rate Spectra";
    }
    counter.textContent = `${textIn.value.length}/1000`;
  }

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!user) return toast("Still connecting, try again in a second");
    if (!rating) return toast("Pick a star rating first");
    submit.setAttribute("aria-busy", "true");
    const data = {
      rating, name: nameIn.value.trim().slice(0, 40), text: textIn.value.trim().slice(0, 1000),
      source: "web", appVersion: "", updatedAt: serverTimestamp()
    };
    try {
      const ref = doc(col, user.uid);
      if (mine) await updateDoc(ref, data); else await setDoc(ref, { ...data, createdAt: serverTimestamp() });
      toast(mine ? "Review updated" : "Thanks for your review!");
      await Promise.all([loadMine(), loadSummary(), loadList(true)]);
    } catch (err) {
      console.warn(err);
      toast(err.code !== "permission-denied" ? "Could not save your review"
        : mine ? "Please wait 30 seconds between edits"
        : "Almost there! Please wait a minute and try again");
    } finally { submit.removeAttribute("aria-busy"); }
  });

  del.addEventListener("click", async () => {
    if (!user || !confirm("Delete your review?")) return;
    try {
      await deleteDoc(doc(col, user.uid));
      rating = 0; paint(0); nameIn.value = ""; textIn.value = ""; toast("Review deleted");
      await Promise.all([loadMine(), loadSummary(), loadList(true)]);
    } catch (e) { toast("Could not delete your review"); }
  });

  loadSummary(); loadList(true);
  onAuthStateChanged(auth, async (u) => {
    if (!u) { signInAnonymously(auth).catch((e) => { console.warn(e); toast("Sign-in failed, reviews are read-only"); }); return; }
    user = u; form.removeAttribute("inert"); await loadMine();
  });
}
