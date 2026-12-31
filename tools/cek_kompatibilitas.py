#!/usr/bin/env python3
"""Cek fitur Android baru yang dipakai tanpa penjagaan versi."""

import re
import sys
from pathlib import Path

FITUR_BARU = {
    "RenderEffect": 31,
    "createBlurEffect": 31,
    "setRenderEffect": 31,
    "dynamicDarkColorScheme": 31,
    "dynamicLightColorScheme": 31,
    "SplashScreen": 31,
    "POST_NOTIFICATIONS": 33,
    "OnBackInvokedCallback": 33,
}

PENJAGA = ("SDK_INT", "RequiresApi", "VERSION_CODES")

def baca_min_sdk(akar):
    for nama in ("app/build.gradle", "app/build.gradle.kts"):
        berkas = akar / nama
        if berkas.exists():
            cocok = re.search(r"minSdk(?:Version)?\s*[= ]\s*(\d+)",
                              berkas.read_text(errors="ignore"))
            if cocok:
                return int(cocok.group(1))
    return None

def main():
    akar = Path(__file__).resolve().parent.parent
    min_sdk = baca_min_sdk(akar)
    print(f"minSdk proyek: {min_sdk if min_sdk else 'tidak ketemu'}")

    masalah = 0
    for berkas in akar.rglob("*.java"):
        if "build" in berkas.parts:
            continue
        baris_baris = berkas.read_text(errors="ignore").splitlines()
        isi = "\n".join(baris_baris)
        dijaga = any(kata in isi for kata in PENJAGA)

        for nomor, baris in enumerate(baris_baris, start=1):
            for fitur, api in FITUR_BARU.items():
                if fitur in baris and min_sdk and min_sdk < api and not dijaga:
                    print(f"⚠️  {berkas.relative_to(akar)}:{nomor} "
                          f"pakai {fitur} (API {api}+) tanpa cek versi")
                    masalah += 1

    if masalah:
        print(f"\n{masalah} titik rawan crash di Android lama.")
        print("Bungkus pakai: if (Build.VERSION.SDK_INT >= 31) { ... }")
        return 1
    print("\n✅ Aman, tidak ada fitur baru tanpa penjagaan versi.")
    return 0

if __name__ == "__main__":
    sys.exit(main())
