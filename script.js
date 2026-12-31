/* =========================================================
   iTama Website V2.0
   by Tama-ID
   Author: Rahmad Pratama
   GitHub: rhmdprtma
   Optimized for GitHub Pages
========================================================= */

"use strict";

/* =========================
   CONFIGURATION
========================= */

const CONFIG = {
  repository: "rhmdprtma/iTama",
  api: "https://api.github.com",
  releasesPage: "https://github.com/rhmdprtma/iTama/releases",
  repositoryPage: "https://github.com/rhmdprtma/iTama",
  typingText: "Experience iPhone style on Android."
};

const $ = (id) => document.getElementById(id);

const reducedMotion = window.matchMedia(
  "(prefers-reduced-motion: reduce)"
).matches;

/* =========================
   SAFE TEXT & URL HELPERS
========================= */

function setText(id, value) {
  const element = $(id);
  if (element) element.textContent = value;
}

function setLink(id, url) {
  const element = $(id);
  if (!element) return;

  try {
    const parsed = new URL(url);

    if (
      parsed.protocol !== "https:" ||
      !["github.com", "objects.githubusercontent.com"].includes(
        parsed.hostname
      )
    ) {
      element.href = CONFIG.releasesPage;
      return;
    }

    element.href = parsed.href;
  } catch {
    element.href = CONFIG.releasesPage;
  }
}

function formatDate(dateValue) {
  if (!dateValue) return "Tanggal tidak tersedia";

  const date = new Date(dateValue);

  if (Number.isNaN(date.getTime())) {
    return "Tanggal tidak tersedia";
  }

  return new Intl.DateTimeFormat("id-ID", {
    day: "numeric",
    month: "long",
    year: "numeric"
  }).format(date);
}

/* =========================
   MOBILE NAVIGATION
========================= */

const menuBtn = $("menuBtn");
const navLinks = $("navLinks");

function closeMenu() {
  if (!menuBtn || !navLinks) return;

  navLinks.classList.remove("open");
  menuBtn.setAttribute("aria-expanded", "false");
  menuBtn.setAttribute("aria-label", "Buka menu navigasi");
}

function toggleMenu() {
  if (!menuBtn || !navLinks) return;

  const isOpen = navLinks.classList.toggle("open");

  menuBtn.setAttribute("aria-expanded", String(isOpen));
  menuBtn.setAttribute(
    "aria-label",
    isOpen ? "Tutup menu navigasi" : "Buka menu navigasi"
  );
}

if (menuBtn && navLinks) {
  menuBtn.addEventListener("click", toggleMenu);

  navLinks.querySelectorAll("a").forEach((link) => {
    link.addEventListener("click", closeMenu);
  });

  document.addEventListener("click", (event) => {
    if (
      navLinks.classList.contains("open") &&
      !navLinks.contains(event.target) &&
      !menuBtn.contains(event.target)
    ) {
      closeMenu();
    }
  });

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && navLinks.classList.contains("open")) {
      closeMenu();
      menuBtn.focus();
    }
  });
}

/* =========================
   LIVE DATE & CLOCK
========================= */

function updateClock() {
  const now = new Date();

  const time = new Intl.DateTimeFormat("id-ID", {
    hour: "2-digit",
    minute: "2-digit",
    hour12: false
  }).format(now);

  const day = new Intl.DateTimeFormat("id-ID", {
    weekday: "long"
  }).format(now);

  const date = new Intl.DateTimeFormat("id-ID", {
    day: "numeric",
    month: "long"
  }).format(now);

  setText("clock", time);
  setText("day", day);
  setText("date", date);
  setText("baClock", time);
}

updateClock();
setInterval(updateClock, 15000);

/* =========================
   APP ICON PREVIEW
========================= */

const applications = [
  { name: "Kamera", icon: "📷", className: "ic-camera" },
  { name: "Foto", icon: "🖼️", className: "ic-photos" },
  { name: "Musik", icon: "🎵", className: "ic-music" },
  { name: "Maps", icon: "🗺️", className: "ic-maps" },
  { name: "Jam", icon: "⏰", className: "ic-clock" },
  { name: "Cuaca", icon: "🌤️", className: "ic-weather" },
  { name: "Catatan", icon: "📝", className: "ic-notes" },
  { name: "Pengaturan", icon: "⚙️", className: "ic-settings" }
];

const dockApplications = [
  { name: "Telepon", icon: "📞", className: "ic-phone" },
  { name: "Pesan", icon: "💬", className: "ic-msg" },
  { name: "Safari", icon: "🧭", className: "ic-safari" },
  { name: "Musik", icon: "🎵", className: "ic-music" }
];

function createAppIcon(app) {
  const wrapper = document.createElement("div");
  wrapper.className = "app";
  wrapper.setAttribute("aria-label", app.name);

  const icon = document.createElement("div");
  icon.className = `app-icon ${app.className}`;
  icon.textContent = app.icon;

  const label = document.createElement("span");
  label.textContent = app.name;

  wrapper.append(icon, label);

  return wrapper;
}

function renderApps(containerId, items) {
  const container = $(containerId);
  if (!container) return;

  container.replaceChildren();

  items.forEach((app) => {
    container.appendChild(createAppIcon(app));
  });
}

function renderPhoneApps() {
  renderApps("appGrid", applications);
  renderApps("dock", dockApplications);
  renderApps("baApps", applications);
  renderApps("baDock", dockApplications);
}

renderPhoneApps();

/* =========================
   DYNAMIC ISLAND
========================= */

const island = $("island");

if (island) {
  island.addEventListener("click", () => {
    const opened = island.classList.toggle("open");
    island.setAttribute("aria-pressed", String(opened));
  });
}

/* =========================
   CONTROL CENTER
========================= */

const ccButton = $("ccBtn");
const controlCenter = $("cc");

function closeControlCenter() {
  if (!controlCenter || !ccButton) return;

  controlCenter.classList.remove("open");
  controlCenter.setAttribute("aria-hidden", "true");
  ccButton.setAttribute("aria-expanded", "false");
}

function toggleControlCenter() {
  if (!controlCenter || !ccButton) return;

  const opened = controlCenter.classList.toggle("open");

  controlCenter.setAttribute("aria-hidden", String(!opened));
  ccButton.setAttribute("aria-expanded", String(opened));
}

if (ccButton && controlCenter) {
  controlCenter.setAttribute("aria-hidden", "true");

  ccButton.addEventListener("click", toggleControlCenter);

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
      closeControlCenter();
    }
  });
}

/* =========================
   BEFORE / AFTER SLIDER
========================= */

const range = $("baRange");
const afterPreview = $("baAfter");

function updateBeforeAfter() {
  if (!range || !afterPreview) return;

  const value = Math.min(
    100,
    Math.max(0, Number(range.value) || 50)
  );

  afterPreview.style.clipPath = `inset(0 0 0 ${value}%)`;
  range.setAttribute("aria-valuenow", String(value));
}

if (range) {
  range.addEventListener("input", updateBeforeAfter);
  updateBeforeAfter();
}

/* =========================
   SCROLL REVEAL
========================= */

function initializeReveal() {
  const elements = document.querySelectorAll(".reveal");

  if (reducedMotion || !("IntersectionObserver" in window)) {
    elements.forEach((element) => {
      element.classList.add("visible");
    });
    return;
  }

  const observer = new IntersectionObserver(
    (entries, currentObserver) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add("visible");
          currentObserver.unobserve(entry.target);
        }
      });
    },
    {
      threshold: 0.12,
      rootMargin: "0px 0px -35px 0px"
    }
  );

  elements.forEach((element) => observer.observe(element));
}

initializeReveal();

/* =========================
   SCROLL PROGRESS
========================= */

function updateScrollProgress() {
  const progress = $("scrollProgress");
  if (!progress) return;

  const scrollable =
    document.documentElement.scrollHeight - window.innerHeight;

  const percentage =
    scrollable > 0
      ? (window.scrollY / scrollable) * 100
      : 0;

  progress.style.width = `${Math.min(100, Math.max(0, percentage))}%`;
}

window.addEventListener("scroll", updateScrollProgress, {
  passive: true
});

window.addEventListener("resize", updateScrollProgress);
updateScrollProgress();

/* =========================
   HERO TYPING EFFECT
========================= */

function initializeTyping() {
  const target = $("typed");
  if (!target) return;

  if (reducedMotion) {
    target.textContent = CONFIG.typingText;
    return;
  }

  let index = 0;

  target.textContent = "";

  function typeNext() {
    if (index >= CONFIG.typingText.length) return;

    target.textContent += CONFIG.typingText.charAt(index);
    index++;

    setTimeout(typeNext, 55);
  }

  typeNext();
}

initializeTyping();

/* =========================
   GITHUB RELEASE API
========================= */

async function fetchGitHubReleases() {
  const endpoint =
    `${CONFIG.api}/repos/${CONFIG.repository}/releases?per_page=100`;

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 12000);

  try {
    const response = await fetch(endpoint, {
      method: "GET",
      headers: {
        Accept: "application/vnd.github+json"
      },
      signal: controller.signal
    });

    if (!response.ok) {
      throw new Error(`GitHub API error: ${response.status}`);
    }

    const releases = await response.json();

    if (!Array.isArray(releases)) {
      throw new Error("Format data rilis tidak valid");
    }

    return releases;
  } finally {
    clearTimeout(timeout);
  }
}

function getLatestRelease(releases) {
  return (
    releases.find(
      (release) => !release.draft && !release.prerelease
    ) || null
  );
}

function getApkAsset(release) {
  if (!release || !Array.isArray(release.assets)) return null;

  return release.assets.find((asset) =>
    String(asset.name || "").toLowerCase().endsWith(".apk")
  ) || null;
}

function updateDownloadLinks(url) {
  const ids = [
    "releaseDownload",
    "downloadBtn",
    "navDownload",
    "bottomDownload"
  ];

  ids.forEach((id) => setLink(id, url));
}

function updateReleaseStats(releases) {
  const downloadStats = $("downloadStats");
  if (!downloadStats) return;

  const total = releases.reduce((sum, release) => {
    const assets = Array.isArray(release.assets)
      ? release.assets
      : [];

    return (
      sum +
      assets.reduce(
        (assetSum, asset) =>
          assetSum + (Number(asset.download_count) || 0),
        0
      )
    );
  }, 0);

  downloadStats.textContent = total.toLocaleString("id-ID");
}

function displayRelease(release) {
  if (!release) {
    setText("releaseVersion", "Belum tersedia");
    setText("releaseDate", "Belum ada rilis publik");
    setText("apkInfo", "File APK belum tersedia");
    setText("releaseNotes", "Belum ada catatan rilis.");

    updateDownloadLinks(CONFIG.releasesPage);
    return;
  }

  const apk = getApkAsset(release);

  setText(
    "releaseVersion",
    release.tag_name || release.name || "Versi terbaru"
  );

  setText("releaseDate", formatDate(release.published_at));

  if (apk) {
    setText(
      "apkInfo",
      `${apk.name} • ${formatBytes(apk.size)}`
    );

    updateDownloadLinks(apk.browser_download_url);
  } else {
    setText("apkInfo", "APK belum dilampirkan pada rilis ini");
    updateDownloadLinks(release.html_url || CONFIG.releasesPage);
  }

  const notes = release.body
    ? release.body.trim()
    : "Tidak ada catatan rilis.";

  setText("releaseNotes", notes);
}

function formatBytes(bytes) {
  const size = Number(bytes);

  if (!Number.isFinite(size) || size <= 0) {
    return "Ukuran tidak diketahui";
  }

  const units = ["B", "KB", "MB", "GB"];
  const index = Math.min(
    Math.floor(Math.log(size) / Math.log(1024)),
    units.length - 1
  );

  return `${(size / Math.pow(1024, index)).toFixed(2)} ${units[index]}`;
}

async function initializeGitHub() {
  setText("releaseVersion", "Memuat...");
  setText("releaseDate", "Menghubungkan ke GitHub...");
  setText("apkInfo", "Memeriksa file APK...");

  try {
    const releases = await fetchGitHubReleases();

    const latest = getLatestRelease(releases);

    displayRelease(latest);
    updateReleaseStats(releases);

  } catch (error) {
    console.error("iTama GitHub API:", error);

    setText("releaseVersion", "Informasi sementara tidak tersedia");
    setText("releaseDate", "Silakan cek halaman GitHub");
    setText("apkInfo", "Tidak dapat mengambil informasi APK");
    setText(
      "releaseNotes",
      "Informasi rilis belum dapat dimuat. Buka halaman GitHub untuk melihat versi terbaru."
    );

    updateDownloadLinks(CONFIG.releasesPage);
  }
}

initializeGitHub();

/* =========================
   PHONE TILT EFFECT
========================= */

function initializePhoneTilt() {
  const phone = $("phone");

  if (!phone || reducedMotion) return;

  const supportsHover = window.matchMedia(
    "(hover: hover) and (pointer: fine)"
  ).matches;

  if (!supportsHover) return;

  phone.addEventListener("pointermove", (event) => {
    const rect = phone.getBoundingClientRect();

    const x = (event.clientX - rect.left) / rect.width;
    const y = (event.clientY - rect.top) / rect.height;

    const rotateY = (x - 0.5) * 8;
    const rotateX = (0.5 - y) * 8;

    phone.style.transform =
      `perspective(900px) rotateX(${rotateX}deg) rotateY(${rotateY}deg)`;
  });

  phone.addEventListener("pointerleave", () => {
    phone.style.transform = "";
  });
}

initializePhoneTilt();

/* =========================
   FOOTER YEAR
========================= */

setText("year", new Date().getFullYear());

/* =========================
   EXTERNAL LINK SAFETY
========================= */

document.querySelectorAll('a[target="_blank"]').forEach((link) => {
  link.setAttribute("rel", "noopener noreferrer");
});

/* =========================
   INITIALIZATION COMPLETE
========================= */

console.info(
  "%c iTama Website V2.0 ",
  "background:#111827;color:#60a5fa;padding:8px 12px;border-radius:8px;font-weight:bold;"
);

console.info("Developed by Tama-ID | Rahmad Pratama");
