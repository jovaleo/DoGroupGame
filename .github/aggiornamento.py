#!/usr/bin/env python3
"""Su un Android simulato una versione vecchia si accorge che ne è uscita una nuova, e la fa scaricare dal browser.

    aggiornamento.py <cartella delle immagini> <APK con un numero basso>
"""
import os
import re
import subprocess
import sys
import time

APP = "com.jovaleo.dogroupgame"
cartella, vecchio = sys.argv[1:]


def adb(*comando):
    esito = subprocess.run(["adb", *comando], capture_output=True)
    if esito.returncode != 0:
        raise RuntimeError(f"{comando}: {(esito.stdout + esito.stderr).decode(errors='replace')}")
    return esito.stdout


def shell(comando):
    return adb("shell", comando).decode(errors="replace").strip()


def foto(nome):
    os.makedirs(cartella, exist_ok=True)
    with open(f"{cartella}/{nome}.png", "wb") as file:
        file.write(adb("exec-out", "screencap", "-p"))


def in_primo_piano():
    return " ".join(re.findall(r"mCurrentFocus=.*", shell("dumpsys window")))


def apri():
    shell(f"am force-stop {APP}")
    shell(f"am start -W -n {APP}/.GiocoActivity")
    time.sleep(5)


def tocca_scarica():
    """Il pulsante lo disegna l'app, quindi Android non sa che c'è: sta a 38 unità dal fondo."""
    l, a = map(int, re.findall(r"(\d+)x(\d+)", shell("wm size"))[-1])
    shell(f"input tap {l // 2} {int(a - 38 * min(l / 390, a / 760))}")
    time.sleep(3)


subprocess.run(["adb", "uninstall", APP], capture_output=True)
adb("install", vecchio)
permessi = re.findall(r"android\.permission\.\w+", shell(f"dumpsys package {APP}"))
if set(permessi) != {"android.permission.INTERNET"}:
    sys.exit(f"::error::Aggiornamento: i permessi sono {set(permessi)}. Con altri Play Protect può bloccare l'app")

# Appena acceso, il simulatore può non avere ancora la rete: si riapre l'app, come farebbe chiunque.
for _ in range(9):
    apri()
    foto("prima-schermata")
    adb("logcat", "-c")
    tocca_scarica()
    if APP not in in_primo_piano():
        break
foto("browser")
aperte = re.findall(r"START u0 \{.*", shell("logcat -d"))
print("In primo piano:", in_primo_piano(), "\nAperte:", *aperte, sep="\n  ")
if not any("dat=https://github.com/" in riga for riga in aperte):
    sys.exit("::error::Aggiornamento: il pulsante non apre la versione nuova nel browser")
