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


# Quello che toccherebbe chi vuole installarla. Mai «Install anyway», che scavalca Play Protect.
PASSI = ("settings", "allow from this source", "continue", "install", "accept", "agree", "scan app", "scan", "got it")


def prova(apk):
    nome = apk.rsplit("/", 1)[-1]
    adb("uninstall", APP)
    adb("shell", "am force-stop com.google.android.packageinstaller; rm -f /sdcard/Download/*.apk; input keyevent HOME")
    adb("push", apk, f"/sdcard/Download/{nome}")
    adb("logcat", "-c")
    adb("shell", "am start -W -a android.intent.action.VIEW -t vnd.android.document/directory -d content://com.android.externalstorage.documents/document/primary%3ADownload")
    time.sleep(3)
    prima, toccati, esito, cambiata = None, [], "niente per 45 secondi", time.time()
    while time.time() < cambiata + 45:
        nodi = finestra()
        testi = [n.get("text") for n in nodi if n.get("text")]
        if testi != prima:
            prima, cambiata = testi, time.time()
            dico(testi)
            foto(f"{nome}-{len(toccati)}")
        tutto = " ".join(testi).lower()
        if "blocked" in tutto or "harmful" in tutto:
            esito = "BLOCCATA DA PLAY PROTECT"
            break
        if "open" in [t.lower() for t in testi]:
            esito = "installata"
            break
        if "not installed" in tutto:
            esito = "non installata"
            break
        for passo in (nome.lower(), *PASSI):
            nodo = next((n for n in nodi if n.get("text", "").lower() == passo), None)
            if nodo is not None and (passo, testi) not in toccati:
                toccati.append((passo, testi))
                dico(f"Tocco «{passo}»")
                tocca(nodo)
                break
        time.sleep(1)
    dico(f"ESITO {nome}: {esito}; versione {installata() or 'nessuna'}")
    print(adb("shell", "logcat -d -v time | grep -E 'VerifyApps|PlayProtect|INSTALL_FAILED' | cut -c1-260 | tail -30"))


dico(adb("shell", "getprop ro.build.fingerprint"))
# Play Protect acceso, com'è di solito su un telefono vero.
adb("shell", "settings put global package_verifier_user_consent 1; settings put global package_verifier_enable 1")
for uno in sys.argv[1:]:
    prova(uno)
