"use strict";
const REPO="rhmdprtma/iTama";
const RELEASES_URL=`https://api.github.com/repos/${REPO}/releases`;
const LATEST_URL=`https://github.com/${REPO}/releases/latest`;
const $=id=>document.getElementById(id);

/* MOBILE NAVIGATION */
const menuBtn=$("menuBtn"),navLinks=$("navLinks");
menuBtn.addEventListener("click",()=>{const open=navLinks.classList.toggle("open");menuBtn.setAttribute("aria-expanded",String(open));menuBtn.textContent=open?"✕":"☰";});
navLinks.querySelectorAll("a").forEach(link=>{link.addEventListener("click",()=>{navLinks.classList.remove("open");menuBtn.setAttribute("aria-expanded","false");menuBtn.textContent="☰";});});

/* HERO TEXT */
const phrases=["Pengalaman ala iPhone, di Android kamu.","Eksplorasi tampilan Liquid Glass.","Kenali project iTama dari Tama-ID.","Built with Purpose."];
let phraseIndex=0,charIndex=0,deleting=false;
function typeText(){const current=phrases[phraseIndex];$("typed").textContent=current.slice(0,charIndex);
if(!deleting){charIndex++;if(charIndex>current.length){deleting=true;setTimeout(typeText,1500);return;}}
else{charIndex--;if(charIndex<=0){charIndex=0;deleting=false;phraseIndex=(phraseIndex+1)%phrases.length;}}
setTimeout(typeText,deleting?30:55);}
typeText();

/* CLOCK AND DATE */
function updateClock(){const now=new Date();const time=now.toLocaleTimeString("id-ID",{hour:"2-digit",minute:"2-digit",hour12:false});
$("clock").textContent=time;$("baClock").textContent=time;
$("date").textContent=now.getDate();$("day").textContent=now.toLocaleDateString("id-ID",{weekday:"long"});}
updateClock();setInterval(updateClock,10000);
$("year").textContent=new Date().getFullYear();

/* PREVIEW APP ICONS */
const icons=[
["ic-camera","Kamera",'<path d="M4 7h3l2-2h6l2 2h3a1 1 0 0 1 1 1v10a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V8a1 1 0 0 1 1-1zm8 11a4.5 4.5 0 1 0 0-9 4.5 4.5 0 0 0 0 9z"/>'],
["ic-photos","Foto",'<g opacity=".85"><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#f6c343"/><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#f08a24" transform="rotate(45 12 12)"/><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#e64533" transform="rotate(90 12 12)"/><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#d6336c" transform="rotate(135 12 12)"/><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#7048b6" transform="rotate(180 12 12)"/><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#2f6fd0" transform="rotate(225 12 12)"/><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#3aa655" transform="rotate(270 12 12)"/><ellipse cx="12" cy="6.6" rx="2.1" ry="3.6" fill="#8bc34a" transform="rotate(315 12 12)"/></g>'],
["ic-music","Musik",'<path d="M9 18.5A2.5 2.5 0 1 1 6.5 16c.54 0 1.04.17 1.5.47V5l11-2v12.5a2.5 2.5 0 1 1-2-2.45V6.1L9 7.6v10.9z"/>'],
["ic-maps","Peta",'<rect x="2" y="2" width="20" height="20" rx="4" fill="#b8e6a0"/><path d="M2 9l7-3 6 3 7-3v16H2z" fill="#8fd07a"/><path d="M2 17l8-6 5 4 7-5" stroke="#fff" stroke-width="3.4" fill="none"/><path d="M9 22V8" stroke="#ffd94d" stroke-width="3"/><circle cx="16.5" cy="7.5" r="3.4" fill="#fa2d48"/><circle cx="16.5" cy="7.5" r="1.3" fill="#fff"/>'],
["ic-clock","Jam",'<circle cx="12" cy="12" r="10" fill="#fff"/><g stroke="#111" stroke-width="1.6" stroke-linecap="round"><path d="M12 3.4v2M12 18.6v2M3.4 12h2M18.6 12h2"/></g><path d="M12 12V7.5M12 12l3.4 2" stroke="#111" stroke-width="1.9" stroke-linecap="round" fill="none"/><path d="M12 12l-2.6 4.4" stroke="#ff9f0a" stroke-width="1.1" stroke-linecap="round"/><circle cx="12" cy="12" r="1.1" fill="#111"/>'],
["ic-weather","Cuaca",'<circle cx="8.5" cy="8" r="3.6" fill="#ffd60a"/><path d="M7.5 20h9.6a4.2 4.2 0 0 0 .7-8.3A5.8 5.8 0 0 0 6.6 13 3.8 3.8 0 0 0 7.5 20z" fill="#fff"/>'],
["ic-notes","Catatan",'<g fill="#c9c9d1"><rect x="4.5" y="10.5" width="15" height="1.7" rx=".85"/><rect x="4.5" y="14" width="15" height="1.7" rx=".85"/><rect x="4.5" y="17.5" width="10" height="1.7" rx=".85"/></g>'],
["ic-settings","Pengaturan",'<g fill="#636366"><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2"/><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2" transform="rotate(45 12 12)"/><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2" transform="rotate(90 12 12)"/><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2" transform="rotate(135 12 12)"/><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2" transform="rotate(180 12 12)"/><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2" transform="rotate(225 12 12)"/><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2" transform="rotate(270 12 12)"/><rect x="10.6" y="2.6" width="2.8" height="4.6" rx="1.2" transform="rotate(315 12 12)"/></g><circle cx="12" cy="12" r="5.4" fill="#8e8e93"/><circle cx="12" cy="12" r="2.5" fill="#e8e8ec"/>'],
["ic-store","App Store",'<g fill="#fff"><rect x="6.2" y="4.6" width="2.7" height="15" rx="1.35" transform="rotate(24 7.5 12)"/><rect x="15.1" y="4.6" width="2.7" height="15" rx="1.35" transform="rotate(-24 16.5 12)"/><rect x="4.6" y="14.6" width="14.8" height="2.7" rx="1.35"/></g>'],
["ic-wallet","Dompet",'<rect x="3.5" y="4.5" width="17" height="4.6" rx="2" fill="#64d2ff"/><rect x="3.5" y="8.6" width="17" height="4.6" rx="2" fill="#ffd60a"/><rect x="3.5" y="12.7" width="17" height="4.6" rx="2" fill="#ff6482"/><rect x="3.5" y="16.8" width="17" height="3.4" rx="1.7" fill="#30d158"/>'],
["ic-safari","Safari",'<circle cx="12" cy="12" r="10" fill="#fff" stroke="#1c6ef2" stroke-width="1.6"/><g stroke="#8e8e93" stroke-width="1.1" stroke-linecap="round"><path d="M12 3.6v1.8M12 18.6v1.8M3.6 12h1.8M18.6 12h1.8"/></g><polygon points="16.8,7.2 13.8,13.8 7.2,16.8 10.2,10.2" fill="#e8e8ec"/><polygon points="16.8,7.2 13.8,13.8 10.2,10.2" fill="#fa2d48"/>'],
["ic-health","Sehat",'<path d="M12 21C7 16.5 3 13.3 3 9.3A4.8 4.8 0 0 1 12 6a4.8 4.8 0 0 1 9 3.3c0 4-4 7.2-9 11.7z"/>'],
["ic-phone","Telepon",'<path d="M6.6 10.8a15.6 15.6 0 0 0 6.6 6.6l2.2-2.2a1 1 0 0 1 1-.24 11.4 11.4 0 0 0 3.6.57 1 1 0 0 1 1 1V20a1 1 0 0 1-1 1A17 17 0 0 1 3 4a1 1 0 0 1 1-1h3.5a1 1 0 0 1 1 1c0 1.25.2 2.45.57 3.6a1 1 0 0 1-.25 1z"/>'],
["ic-msg","Pesan",'<path d="M12 3C6.5 3 2 6.9 2 11.7c0 2.7 1.5 5.1 3.8 6.6L5 22l4.2-2.1c.9.2 1.8.3 2.8.3 5.5 0 10-3.9 10-8.7S17.5 3 12 3z"/>']
];
function appHTML(a){return '<div class="app"><div class="app-icon '+a[0]+'"><svg viewBox="0 0 24 24">'+a[2]+'</svg></div>'+a[1]+'</div>';}
function dockHTML(a){return '<div class="app-icon '+a[0]+'"><svg viewBox="0 0 24 24">'+a[2]+'</svg></div>';}
$("appGrid").innerHTML=icons.slice(0,12).map(appHTML).join("");
const dockIcons=[icons[12],icons[10],icons[13],icons[2]];
$("dock").innerHTML=dockIcons.map(dockHTML).join("");
$("baApps").innerHTML=icons.slice(0,12).map(appHTML).join("");
$("baDock").innerHTML=dockIcons.map(dockHTML).join("");

/* DYNAMIC ISLAND PREVIEW */
$("island").addEventListener("click",()=>{$("island").classList.toggle("open");});

/* CONTROL CENTER PREVIEW */
const cc=$("cc"),ccBtn=$("ccBtn");
function toggleControlCenter(force){const open=typeof force==="boolean"?force:!cc.classList.contains("open");cc.classList.toggle("open",open);ccBtn.textContent=open?"✕ Tutup Pusat Kontrol":"🎛️ Coba Pusat Kontrol";}
ccBtn.addEventListener("click",()=>toggleControlCenter());
document.querySelectorAll(".pill").forEach(pill=>{
function set(e){const r=pill.getBoundingClientRect();let lvl=Math.round((1-(e.clientY-r.top)/r.height)*100);pill.querySelector(".fill").style.height=Math.max(6,Math.min(100,lvl))+"%";}
pill.addEventListener("pointerdown",e=>{set(e);
function move(ev){set(ev);}
function up(){removeEventListener("pointermove",move);removeEventListener("pointerup",up);}
addEventListener("pointermove",move);addEventListener("pointerup",up);});});

/* BEFORE / AFTER SLIDER */
$("baRange").addEventListener("input",event=>{$("baAfter").style.clipPath=`inset(0 0 0 ${event.target.value}%)`;});

/* SCROLL REVEAL */
const revealObserver=new IntersectionObserver(entries=>{entries.forEach(entry=>{if(entry.isIntersecting){entry.target.classList.add("visible");revealObserver.unobserve(entry.target);}});},{threshold:.12});
document.querySelectorAll(".reveal,.feature").forEach(el=>{el.classList.add("reveal");revealObserver.observe(el);});

/* GITHUB RELEASE DATA */
function formatDate(dateString){if(!dateString)return"Tanggal rilis tidak tersedia";const date=new Date(dateString);if(Number.isNaN(date.getTime()))return"Tanggal rilis tidak tersedia";return date.toLocaleDateString("id-ID",{day:"numeric",month:"long",year:"numeric"});}
function showFallback(){$("badge").textContent="iTama — by Tama-ID";$("stats").textContent="Informasi rilis belum dapat dimuat. Buka GitHub untuk melihat versi terbaru.";$("releaseVersion").textContent="Lihat GitHub Releases";$("releaseDate").textContent="Data versi belum tersedia";$("apkInfo").textContent="Periksa file APK pada halaman rilis resmi.";$("releaseNotes").textContent="Catatan rilis belum dapat dimuat. Silakan lihat halaman GitHub.";$("downloadStats").textContent="Statistik unduhan belum tersedia.";}
async function loadReleases(){try{
const response=await fetch(RELEASES_URL,{headers:{Accept:"application/vnd.github+json"}});
if(!response.ok)throw new Error("GitHub API unavailable");
const releases=await response.json();
if(!Array.isArray(releases)||releases.length===0)throw new Error("No releases");
const latest=releases.find(release=>!release.draft&&!release.prerelease)||releases[0];
const assets=latest.assets||[];
const apk=assets.find(asset=>asset.name.toLowerCase().endsWith(".apk"));
const totalDownloads=releases.reduce((sum,release)=>sum+(release.assets||[]).reduce((assetSum,asset)=>assetSum+(Number(asset.download_count)||0),0),0);
$("badge").textContent=`✨ Versi ${latest.tag_name||"Terbaru"}`;
$("releaseVersion").textContent=latest.name||latest.tag_name||"Rilis terbaru";
$("releaseDate").textContent="Dipublikasikan: "+formatDate(latest.published_at);
$("releaseNotes").textContent=latest.body||"Belum ada catatan pembaruan untuk rilis ini.";
$("downloadStats").textContent=`Total unduhan aset rilis: ${totalDownloads.toLocaleString("id-ID")} kali.`;
if(apk){const sizeMB=(apk.size/1048576).toFixed(1).replace(".",",");
$("apkInfo").textContent=`${apk.name} · ${sizeMB} MB`;
$("stats").textContent=`Versi ${latest.tag_name||"terbaru"} · ${totalDownloads.toLocaleString("id-ID")} unduhan`;
$("downloadBtn").href=apk.browser_download_url;$("releaseDownload").href=apk.browser_download_url;
$("downloadBtn").setAttribute("download","");$("releaseDownload").setAttribute("download","");}
else{$("apkInfo").textContent="File APK tidak ditemukan pada rilis terbaru. Periksa halaman GitHub.";
$("stats").textContent="Rilis ditemukan. Periksa file unduhan di GitHub.";
$("downloadBtn").href=latest.html_url||LATEST_URL;$("releaseDownload").href=latest.html_url||LATEST_URL;}
$("navDownload").href=apk?apk.browser_download_url:LATEST_URL;
$("bottomDownload").href=apk?apk.browser_download_url:LATEST_URL;
}catch(error){console.warn("Tidak dapat mengambil data rilis:",error);showFallback();}}
loadReleases();

/* TAMBAHAN: garis progres scroll + HP miring mengikuti pointer */
const progress=document.createElement("div");progress.id="scrollProgress";document.body.appendChild(progress);
addEventListener("scroll",()=>{const max=document.documentElement.scrollHeight-innerHeight;progress.style.width=(max>0?scrollY/max*100:0)+"%";},{passive:true});
const phone=$("phone");
if(matchMedia("(hover:hover)").matches){
phone.addEventListener("pointermove",e=>{const r=phone.getBoundingClientRect();const x=(e.clientX-r.left)/r.width-.5;const y=(e.clientY-r.top)/r.height-.5;phone.style.transform=`rotateY(${x*10}deg) rotateX(${-y*10}deg)`;});
phone.addEventListener("pointerleave",()=>{phone.style.transform="";});
}
