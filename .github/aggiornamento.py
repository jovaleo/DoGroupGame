#!/usr/bin/env python3
"""Aggiorna l'app su un Android simulato, come farebbe chi la usa: dal pulsante fino alla versione nuova.

    aggiornamento.py <cartella delle immagini> <APK installato> <APK nuovo> <APK più nuovo>...

Sono tutte versioni di prova, con la stessa firma. Android deve essere in inglese.
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

APP = "com.jovaleo.dogroupgame"
# Le righe che dicono perché un'installazione non va, senza quelle dei comandi di questo script.
REGISTRO = "grep -iE 'dogroupgame|AndroidRuntime|PackageInstaller|PackageManager' | grep -vE 'artd|[DI]/AndroidRuntime|phemeral|Instant App'"
cartella, vecchio, *nuovi = sys.argv[1:]
immagini = 0


def adb(*comando, ingresso=None):
    esito = subprocess.run(["adb", *comando], input=ingresso, capture_output=True)
    if esito.returncode != 0:
        raise RuntimeError(f"{comando}: {(esito.stdout + esito.stderr).decode(errors='replace')}")
    return esito.stdout


def shell(comando):
    return adb("shell", comando).decode(errors="replace").strip()


def foto(nome):
    global immagini
    immagini += 1
    os.makedirs(cartella, exist_ok=True)
    with open(f"{cartella}/{immagini}-{nome}.png", "wb") as file:
        file.write(adb("exec-out", "screencap", "-p"))
    print(f"{immagini}. {nome}", flush=True)


def aspetta(che_cosa, prova, secondi=30):
    """Riprova finché succede. Se non succede dice che cosa si vedeva."""
    fine = time.time() + secondi
    while time.time() < fine:
        esito = prova()
        if esito:
            return esito
        time.sleep(1)
    foto("fermo-qui")
    print("Sullo schermo:", [n.get("text") for n in finestra() if n.get("text")], in_primo_piano())
    print(shell(f"logcat -d -v time | {REGISTRO} | tail -60"))
    sys.exit(f"::error::Aggiornamento: {che_cosa}")


def finestra():
    """Tutto quello che c'è nella finestra aperta. Niente, se si sta ancora muovendo."""
    try:
        shell("uiautomator dump /sdcard/finestra.xml")
        return list(ET.fromstring(shell("cat /sdcard/finestra.xml")).iter("node"))
    except (RuntimeError, ET.ParseError):
        return []


def tocca(*nomi):
    def prova():
        for nodo in finestra():
            if nodo.get("text", "").lower() in [n.lower() for n in nomi]:
                x1, y1, x2, y2 = map(int, re.findall(r"\d+", nodo.get("bounds")))
                shell(f"input tap {(x1 + x2) // 2} {(y1 + y2) // 2}")
                return True

    aspetta(f"non compare {' o '.join(nomi)}", prova)


def tocca_aggiorna():
    """Il pulsante lo disegna l'app, quindi Android non sa che c'è: sta a 38 unità dal fondo."""
    l, a = map(int, re.findall(r"(\d+)x(\d+)", shell("wm size"))[-1])
    shell(f"input tap {l // 2} {int(a - 38 * min(l / 390, a / 760))}")


def in_primo_piano():
    return " ".join(re.findall(r"mCurrentFocus=.*", shell("dumpsys window")))


def versione():
    return re.search(r"versionName=(\S+)", shell(f"dumpsys package {APP}")).group(1)


def scaricati():
    return shell(f"run-as {APP} ls files 2>/dev/null || true").split()


def apri():
    shell(f"am start -W -n {APP}/.GiocoActivity")
    aspetta("l'app non si apre", lambda: APP in in_primo_piano())


subprocess.run(["adb", "uninstall", APP], capture_output=True)
adb("install", vecchio)
print("Installata la", versione())


def scarica():
    # Appena acceso, il simulatore può non avere ancora la rete: si riapre l'app, come farebbe chiunque.
    shell(f"am force-stop {APP}")
    apri()
    for _ in range(15):
        if "aggiornamento.apk" in scaricati():
            return True
        time.sleep(1)


aspetta("l'app non scarica da GitHub l'ultima versione pubblicata", scarica, secondi=90)
time.sleep(2)
tocca_aggiorna()
time.sleep(2)
foto("scaricata-da-github")
# Quella pubblicata è firmata con la chiave vera, e sopra una versione di prova non si installa.
if APP not in in_primo_piano():
    sys.exit(f"::error::Aggiornamento: si offre una versione con un'altra firma ({in_primo_piano()})")


def permesso():
    """La prima volta Android manda nelle impostazioni, e quando si dà il permesso chiude l'app."""
    tocca("Settings")
    tocca("Allow from this source")
    aspetta("il permesso non si accende", lambda: "allow" in shell(f"appops get {APP} REQUEST_INSTALL_PACKAGES"))
    foto("permesso")
    # Certi Android tornano da soli all'installatore, con altri bisogna andare indietro.
    time.sleep(3)
    if "packageinstaller" not in in_primo_piano():
        print("Si torna indietro a mano")
        shell("input keyevent BACK")
    aspetta("dalle impostazioni non si torna all'installatore", lambda: "packageinstaller" in in_primo_piano())


for volta, nuovo in enumerate(nuovi):
    prima = versione()
    shell(f"am force-stop {APP}")
    with open(nuovo, "rb") as file:
        adb("shell", f"run-as {APP} sh -c 'cat > files/aggiornamento.apk'", ingresso=file.read())
    apri()
    time.sleep(3)
    foto("pronta")
    tocca_aggiorna()
    aspetta("il pulsante non apre l'installatore", lambda: "packageinstaller" in in_primo_piano())
    foto("installatore")
    if volta == 0:
        permesso()
        foto("conferma")
    tocca("Update", "Install")
    aspetta("la versione non cambia", lambda: versione() != prima, secondi=60)
    print("Ora è installata la", versione())
    aspetta("alla fine non si può riaprire", lambda: any(n.get("text") == "Open" for n in finestra()))
    foto("installata")
    tocca("Open")
    aspetta("la versione nuova non si apre", lambda: APP in in_primo_piano())
    aspetta("il file scaricato resta lì", lambda: "aggiornamento.apk" not in scaricati())
    time.sleep(1)
    foto("aggiornata")
