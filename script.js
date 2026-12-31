/* =========================================================
   iTama Website V2.1
   Premium Liquid Glass Experience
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
  typingText: "Experience iPhone style on Android.",
  wifiSSID: "iTama",
  requestTimeout: 12000
};

const $ = (id) => document.getElementById(id);

const reducedMotion = window.matchMedia
  ? window.matchMedia("(prefers-reduced-motion: reduce)").matches
  : false;

/* =========================
   SAFE TEXT & URL HELPERS
========================= */

function setText(id, value) {
  const element = $(id);
  if (element) element.textContent = String(value ?? "");
}

function setLink(id, url) {
  const element = $(id);
  if (!element) return;

  const fallback = CONFIG.releasesPage;

  try {
    const parsed = new URL(url);

    const allowedHosts = [
      "github.com",
      "objects.githubusercontent.com",
      "release-assets.githubusercontent.com"
    ];

    if (
      parsed.protocol !== "https:" ||
      !allowedHosts.includes(parsed.hostname)
    ) {
      element.href = fallback;
      return;
    }

    element.href = parsed.href;
  } catch {
    element.href = fallback;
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
  menuBtn.setAttribute("aria-expanded", "false");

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
    day: "numeric"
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

const I = {
  camera:'<svg viewBox="0 0 24 24"><path d="M4 7h3l2-2h6l2 2h3a1 1 0 0 1 1 1v10a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V8a1 1 0 0 1 1-1zm8 3a3.5 3.5 0 1 0 0 7 3.5 3.5 0 0 0 0-7z"/></svg>',
  photos:'<svg viewBox="0 0 24 24"><circle cx="12" cy="7" r="3" fill="#f6c343"/><circle cx="17" cy="12" r="3" fill="#fa2d48" opacity=".75"/><circle cx="12" cy="17" r="3" fill="#0a84ff" opacity=".75"/><circle cx="7" cy="12" r="3" fill="#30d158" opacity=".75"/></svg>',
  music:'<svg viewBox="0 0 24 24"><path d="M9 18V6l10-2v11.5a3.5 3.5 0 1 1-2-3.16V7L11 8.6V18a3.5 3.5 0 1 1-2-3.16z"/></svg>',
  maps:'<svg viewBox="0 0 24 24"><path d="M12 2a7 7 0 0 0-7 7c0 5.2 7 13 7 13s7-7.8 7-13a7 7 0 0 0-7-7zm0 9.5A2.5 2.5 0 1 1 12 6.5a2.5 2.5 0 0 1 0 5z" fill="#fa2d48"/></svg>',
  clock:'<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9" fill="#fff"/><path d="M12 7v5l3.5 2" stroke="#111" stroke-width="1.8" fill="none" stroke-linecap="round"/></svg>',
  weather:'<svg viewBox="0 0 24 24"><circle cx="9" cy="9" r="4" fill="#ffd60a"/><path d="M8 20h9a4 4 0 0 0 .6-7.95A5.5 5.5 0 0 0 7 13.6 3.4 3.4 0 0 0 8 20z" fill="#fff"/></svg>',
  notes:'<svg viewBox="0 0 24 24"><path d="M6 9h12M6 13h12M6 17h8" stroke="#c7c7cc" stroke-width="1.8" stroke-linecap="round"/></svg>',
  settings:'<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="3.2"/><path d="M12 2l1.2 3h-2.4zm0 20l-1.2-3h2.4zM2 12l3-1.2v2.4zm20 0l-3 1.2v-2.4zM4.9 4.9l2.9 1.3-1.7 1.7zm14.2 14.2l-2.9-1.3 1.7-1.7zm0-14.2l-1.3 2.9-1.7-1.7zM4.9 19.1l1.3-2.9 1.7 1.7z"/></svg>',
  phone:'<svg viewBox="0 0 24 24"><path d="M6.6 3h3l1.5 4.5L9 9.5a12 12 0 0 0 5.5 5.5l2-2L21 14.5v3A2.5 2.5 0 0 1 18.4 20 16.5 16.5 0 0 1 4 5.6 2.5 2.5 0 0 1 6.6 3z"/></svg>',
  msg:'<svg viewBox="0 0 24 24"><path d="M12 3C6.5 3 2 6.9 2 11.7c0 2.7 1.5 5.1 3.8 6.6L5 22l4-2c.9.3 1.9.4 3 .4 5.5 0 10-3.9 10-8.7S17.5 3 12 3z"/></svg>',
  safari:'<svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="9" fill="none" stroke="#0a84ff" stroke-width="1.6"/><path d="M15.5 8.5l-2 5-5 2 2-5z" fill="#fa2d48"/></svg>'
};

const applications = [
  { name:"Kamera", icon:I.camera, className:"ic-camera" },
  { name:"Foto", icon:I.photos, className:"ic-photos" },
  { name:"Musik", icon:I.music, className:"ic-music" },
  { name:"Maps", icon:I.maps, className:"ic-maps" },
  { name:"Jam", icon:I.clock, className:"ic-clock" },
  { name:"Cuaca", icon:I.weather, className:"ic-weather" },
  { name:"Catatan", icon:I.notes, className:"ic-notes" },
  { name:"Pengaturan", icon:I.settings, className:"ic-settings" }
];

const dockApplications = [
  { name:"Telepon", icon:I.phone, className:"ic-phone" },
  { name:"Pesan", icon:I.msg, className:"ic-msg" },
  { name:"Safari", icon:I.safari, className:"ic-safari" },
  { name:"Musik", icon:I.music, className:"ic-music" }
];

function createAppIcon(app) {
  const wrapper = document.createElement("div");
  wrapper.className = "app";
  wrapper.setAttribute("aria-label", app.name);

  const icon = document.createElement("div");
  icon.className = `app-icon ${app.className}`;
  icon.innerHTML = app.icon;
  icon.setAttribute("aria-hidden", "true");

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
setText("wifiNetwork", CONFIG.wifiSSID);

/* =========================
   DYNAMIC ISLAND
========================= */

const island = $("island");

function toggleIsland() {
  if (!island) return;

  const opened = island.classList.toggle("open");
  island.setAttribute("aria-pressed", String(opened));
}

if (island) {
  island.addEventListener("click", toggleIsland);

  if (!["BUTTON", "INPUT"].includes(island.tagName)) {
    island.setAttribute("role", "button");
    island.setAttribute("tabindex", "0");
  }

  island.addEventListener("keydown", (event) => {
    if (event.key === "Enter" || event.key === " ") {
      event.preventDefault();
      toggleIsland();
    }
  });
}

/* =========================
   CONTROL CENTER V2.2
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

  const opened = !controlCenter.classList.contains("open");

  controlCenter.classList.toggle("open", opened);
  controlCenter.setAttribute("aria-hidden", String(!opened));
  ccButton.setAttribute("aria-expanded", String(opened));
}

if (ccButton && controlCenter) {
  controlCenter.setAttribute("aria-hidden", "true");
  ccButton.setAttribute("aria-expanded", "false");

  ccButton.addEventListener("click", toggleControlCenter);

  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
      closeControlCenter();
    }
  });
}

/* Control Center notification */

function showCCToast(message) {
  if (!controlCenter) return;

  let toast = $("ccToast");

  if (!toast) {
    toast = document.createElement("div");
    toast.id = "ccToast";
    toast.setAttribute("role", "status");
    controlCenter.appendChild(toast);
  }

  toast.textContent = message;
  toast.classList.add("show");

  clearTimeout(showCCToast.timeout);

  showCCToast.timeout = setTimeout(() => {
    toast.classList.remove("show");
  }, 1500);
}

/* Toggle control buttons */

const ccLabels = {
  wifi: "Wi-Fi",
  cellular: "Data seluler",
  moon: "Mode Jangan Ganggu",
  bluetooth: "Bluetooth",
  lock: "Kunci orientasi",
  record: "Perekaman layar",
  focus: "Mode Fokus",
  flashlight: "Senter",
  airplane: "Mode pesawat",
  darkmode: "Mode gelap",
  camera: "Kamera",
  contrast: "Tampilan"
};

document.querySelectorAll(".cc-item[data-cc]").forEach((button) => {
  const initial = button.getAttribute("aria-pressed") === "true";

  button.classList.toggle("on", initial);

  button.addEventListener("click", () => {
    const active = button.getAttribute("aria-pressed") !== "true";

    button.setAttribute("aria-pressed", String(active));
    button.classList.toggle("on", active);

    const name = ccLabels[button.dataset.cc] || "Kontrol";

    if (button.dataset.cc === "wifi") {
      showCCToast(active ? `Wi-Fi ${CONFIG.wifiSSID} tersambung` : "Wi-Fi nonaktif");
      return;
    }

    showCCToast(name + (active ? " aktif" : " nonaktif"));
  });
});

/* Brightness and volume preview controls */

document.querySelectorAll("[data-cc-pill]").forEach((pill) => {
  const type = pill.dataset.ccPill;
  const label = type === "brightness" ? "Kecerahan" : "Volume";
  const fill = pill.querySelector(".cc-pill-fill");

  let value = 65;

  pill.setAttribute("role", "slider");
  pill.setAttribute("tabindex", "0");
  pill.setAttribute("aria-label", label);
  pill.setAttribute("aria-valuemin", "0");
  pill.setAttribute("aria-valuemax", "100");
  pill.setAttribute("aria-valuenow", String(value));

  function updateLevel(nextValue) {
    value = Math.max(0, Math.min(100, nextValue));

    if (fill) {
      fill.style.height = value + "%";
    }

    pill.setAttribute("aria-valuenow", String(value));
  }

  function setFromPointer(event) {
    const rect = pill.getBoundingClientRect();

    if (!rect.height) return;

    const percentage =
      ((rect.bottom - event.clientY) / rect.height) * 100;

    updateLevel(percentage);
  }

  pill.addEventListener("pointerdown", (event) => {
    event.preventDefault();

    pill.setPointerCapture(event.pointerId);
    setFromPointer(event);
  });

  pill.addEventListener("pointermove", (event) => {
    if (pill.hasPointerCapture(event.pointerId)) {
      setFromPointer(event);
    }
  });

  pill.addEventListener("keydown", (event) => {
    if (event.key === "ArrowUp" || event.key === "ArrowRight") {
      event.preventDefault();
      updateLevel(value + 5);
    }

    if (event.key === "ArrowDown" || event.key === "ArrowLeft") {
      event.preventDefault();
      updateLevel(value - 5);
    }

    if (event.key === "Home") {
      event.preventDefault();
      updateLevel(0);
    }

    if (event.key === "End") {
      event.preventDefault();
      updateLevel(100);
    }
  });

  updateLevel(value);
});

/* Music controls */

document.querySelectorAll("[data-music]").forEach((button) => {
  button.addEventListener("click", () => {
    const action = button.dataset.music;

    if (action === "play") {
      const playing = button.dataset.playing !== "true";

      button.dataset.playing = String(playing);
      button.textContent = playing ? "Ⅱ" : "▶";

      showCCToast(playing ? "Putar musik" : "Musik dijeda");
      return;
    }

    if (action === "prev") {
      showCCToast("Lagu sebelumnya");
    }

    if (action === "next") {
      showCCToast("Lagu berikutnya");
    }
  });
});

/* =========================
   BEFORE / AFTER SLIDER V2.2
========================= */

const range = $("baRange");
const afterPreview = $("baAfter");
const beforeAfterBox = document.querySelector(".ba-box");

function updateBeforeAfter() {
  if (!range || !afterPreview || !beforeAfterBox) return;

  const min = Number(range.min) || 0;
  const max = Number(range.max) || 100;

  const rawValue = Number(range.value);

  const value = Math.max(
    min,
    Math.min(max, Number.isFinite(rawValue) ? rawValue : 50)
  );

  const percentage = ((value - min) / (max - min)) * 100;

  /* Keep the complete preview layers at their original size */
  beforeAfterBox.style.setProperty("--ba", percentage + "%");

  /* Reveal iTama from left to right */
  const rightInset = 100 - percentage;

  afterPreview.style.clipPath =
    `inset(0 ${rightInset}% 0 0)`;

  afterPreview.style.webkitClipPath =
    `inset(0 ${rightInset}% 0 0)`;

  range.setAttribute("aria-valuenow", String(value));
}

if (range && afterPreview && beforeAfterBox) {
  range.addEventListener("input", updateBeforeAfter);
  range.addEventListener("change", updateBeforeAfter);

  updateBeforeAfter();
}

/* =========================
   SCROLL REVEAL
========================= */

function initializeReveal() {
  const elements = document.querySelectorAll(".reveal");

  if (
    reducedMotion ||
    !("IntersectionObserver" in window)
  ) {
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

  progress.style.width =
    `${Math.min(100, Math.max(0, percentage))}%`;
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

  if (typeof fetch !== "function") {
    throw new Error("Browser tidak mendukung Fetch API");
  }

  const controller = new AbortController();

  const timeout = setTimeout(() => {
    controller.abort();
  }, CONFIG.requestTimeout);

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
  const publicReleases = releases
    .filter((release) => {
      return release && !release.draft && !release.prerelease;
    })
    .sort((a, b) => {
      return (
        new Date(b.published_at || b.created_at).getTime() -
        new Date(a.published_at || a.created_at).getTime()
      );
    });

  return publicReleases[0] || null;
}

function getApkAsset(release) {
  if (!release || !Array.isArray(release.assets)) {
    return null;
  }

  return (
    release.assets.find((asset) => {
      return String(asset.name || "")
        .toLowerCase()
        .endsWith(".apk");
    }) || null
  );
}

function updateDownloadLinks(url) {
  const ids = [
    "releaseDownload",
    "downloadBtn",
    "navDownload",
    "bottomDownload"
  ];

  ids.forEach((id) => {
    setLink(id, url);
  });
}

function updateReleaseStats(releases) {
  const downloadStats = $("downloadStats");
  if (!downloadStats) return;

  const total = releases.reduce((sum, release) => {
    const assets = Array.isArray(release.assets)
      ? release.assets
      : [];

    const releaseDownloads = assets.reduce(
      (assetSum, asset) => {
        return assetSum + (Number(asset.download_count) || 0);
      },
      0
    );

    return sum + releaseDownloads;
  }, 0);

  downloadStats.textContent = total.toLocaleString("id-ID");
}

function formatBytes(bytes) {
  const size = Number(bytes);

  if (!Number.isFinite(size) || size <= 0) {
    return "Ukuran tidak diketahui";
  }

  const units = ["B", "KB", "MB", "GB", "TB"];

  const index = Math.min(
    Math.floor(Math.log(size) / Math.log(1024)),
    units.length - 1
  );

  const formatted =
    size / Math.pow(1024, index);

  return `${formatted.toFixed(2)} ${units[index]}`;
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

  setText(
    "releaseDate",
    formatDate(release.published_at)
  );

  if (apk) {
    setText(
      "apkInfo",
      `${apk.name} • ${formatBytes(apk.size)}`
    );

    updateDownloadLinks(apk.browser_download_url);
  } else {
    setText(
      "apkInfo",
      "APK belum dilampirkan pada rilis ini"
    );

    updateDownloadLinks(
      release.html_url || CONFIG.releasesPage
    );
  }

  const notes = release.body
    ? release.body.trim()
    : "Tidak ada catatan rilis.";

  const notesElement = $("releaseNotes");

  if (notesElement) {
    notesElement.textContent = notes;
    notesElement.style.whiteSpace = "pre-wrap";
    notesElement.style.overflowWrap = "anywhere";
  }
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

    setText(
      "releaseVersion",
      "Informasi sementara tidak tersedia"
    );

    setText(
      "releaseDate",
      "Silakan cek halaman GitHub"
    );

    setText(
      "apkInfo",
      "Tidak dapat mengambil informasi APK"
    );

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

  const supportsHover = window.matchMedia
    ? window.matchMedia(
        "(hover: hover) and (pointer: fine)"
      ).matches
    : false;

  if (!supportsHover) return;

  phone.addEventListener("pointermove", (event) => {
    const rect = phone.getBoundingClientRect();

    if (!rect.width || !rect.height) return;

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
  "%c iTama Website V2.1 ",
  "background:#111827;color:#60a5fa;padding:8px 12px;border-radius:8px;font-weight:bold;"
);

console.info(
  "Developed by Tama-ID | Rahmad Pratama"
);
