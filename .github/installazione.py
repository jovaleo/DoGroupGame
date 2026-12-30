#!/usr/bin/env python3
"""Installa degli APK su un Android simulato come fa chi li scarica: li tocca in File, con Play Protect attivo.

    installazione.py <APK>...

Android deve essere in inglese. Scrive nel registro che cosa si vede, e le schermate rimpicciolite.
"""
import base64
import io
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

from PIL import Image

APP = "com.jovaleo.dogroupgame"
inizio = time.time()


def adb(*comando):
    esito = subprocess.run(["adb", *comando], capture_output=True)
    return (esito.stdout + esito.stderr).decode(errors="replace").strip()


def dico(testo):
    print(f"[{time.time() - inizio:5.1f}] {testo}", flush=True)


def foto(titolo):
    png = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout
    try:
        immagine = Image.open(io.BytesIO(png)).convert("RGB")
    except OSError:
        return
    immagine.thumbnail((330, 740))
    piccola = io.BytesIO()
    immagine.save(piccola, "JPEG", quality=50)
    print("FOTO", titolo.replace(" ", "-"), base64.b64encode(piccola.getvalue()).decode(), flush=True)


def finestra():
    adb("shell", "rm -f /sdcard/finestra.xml; uiautomator dump /sdcard/finestra.xml")
    try:
        return list(ET.fromstring(adb("shell", "cat /sdcard/finestra.xml")).iter("node"))
    except ET.ParseError:
        return []


def tocca(nodo):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", nodo.get("bounds")))
    adb("shell", f"input tap {(x1 + x2) // 2} {(y1 + y2) // 2}")


def installata():
    return re.findall(r"versionName=(\S+)", adb("shell", f"dumpsys package {APP}"))


def prova(apk):
    nome = apk.rsplit("/", 1)[-1]
    adb("uninstall", APP)
    adb("shell", "rm -f /sdcard/Download/*.apk; input keyevent HOME")
    adb("push", apk, f"/sdcard/Download/{nome}")
    adb("logcat", "-c")
    adb("shell", "am start -W -a android.intent.action.VIEW -t vnd.android.document/directory -d content://com.android.externalstorage.documents/document/primary%3ADownload")
    time.sleep(3)
    prima, toccati, visto = None, set(), []
    fine = time.time() + 110
    while time.time() < fine:
        nodi = finestra()
        testi = [n.get("text") for n in nodi if n.get("text")]
        if testi != prima:
            prima = testi
            fuoco = " ".join(re.findall(r"mCurrentFocus=\S+ \S+ ([^}]*)", adb("shell", "dumpsys window")))
            dico(f"{fuoco} | {testi}")
            visto += testi
            foto(f"{nome}-{len(toccati)}")
        tutto = " ".join(testi).lower()
        if any(t.lower() == "open" for t in testi) or "not installed" in tutto or "blocked" in tutto or "harmful" in tutto:
            break
        for passo in (nome, "Settings", "Allow from this source", "Install", "INSTALL"):
            nodo = next((n for n in nodi if n.get("text") == passo), None)
            if nodo is not None and passo not in toccati:
                toccati.add(passo)
                dico(f"Tocco «{passo}»")
                tocca(nodo)
                if passo == "Allow from this source":
                    time.sleep(3)
                    if "packageinstaller" not in adb("shell", "dumpsys window | grep mCurrentFocus"):
                        adb("shell", "input keyevent BACK")
                break
        time.sleep(1)
    dico(f"ESITO {nome}: {installata() or 'NON INSTALLATA'}; ultima finestra: {prima}")
    print(adb("shell", "logcat -d -v time | grep -iE 'verif|PlayProtect|INSTALL_FAILED|PackageInstaller' | grep -viE 'artd|dex2oat|WindowManagerShell|InputDispatcher|domain.verif|IntentFilterIntentOp' | cut -c1-240 | tail -40"))


dico(adb("shell", "getprop ro.build.fingerprint"))
for pacchetto in ("com.android.vending", "com.google.android.packageinstaller", "com.google.android.gms", "com.google.android.verifier"):
    versioni = re.findall(r"versionName=(\S+)", adb("shell", f"dumpsys package {pacchetto}"))
    dico(f"{pacchetto}: {versioni[:1]}")
for scelta in ("package_verifier_enable", "package_verifier_user_consent", "verifier_verify_adb_installs"):
    dico(f"{scelta} = {adb('shell', f'settings get global {scelta}')}")
for uno in sys.argv[1:]:
    prova(uno)
