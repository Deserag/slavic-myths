"""CI-only smoke: normal NeoForge client/server, not a GameTest substitute."""
import os
import re
import signal
import subprocess
import sys
import time
from pathlib import Path

mode = sys.argv[1]
if mode not in ("client", "server") or not os.environ.get("CI"):
    raise SystemExit("Run only in an isolated CI checkout with mode client/server")

out = Path("build/ci-badlands") / mode
out.mkdir(parents=True, exist_ok=True)
game = Path("run" if mode == "client" else "run-server")
game.mkdir(exist_ok=True)
# Reject old evidence, never delete a local user's worlds or logs.
if (game / "logs/latest.log").exists() or any((game / "crash-reports").glob("*.txt")):
    raise SystemExit("CI smoke requires a fresh game directory (old evidence found)")
if mode == "server":
    (game / "eula.txt").write_text("eula=true\n", encoding="utf-8")
    (game / "server.properties").write_text(
        "server-ip=127.0.0.1\nonline-mode=false\nlevel-name=ci-smoke-world\n"
        "level-type=minecraft:flat\nview-distance=4\nsimulation-distance=4\n",
        encoding="utf-8",
    )
else:
    if os.environ.get("SLAVICMYTHS_CI_CLIENT_SMOKE") != "1":
        raise SystemExit("Missing explicit client probe opt-in")
    subprocess.run(["glxinfo", "-B"], check=True, stdout=(out / "opengl.txt").open("w"))

ready = (
    re.compile(r"SLAVICMYTHS_CI_CLIENT_READY title_screen_stable_ticks=100")
    if mode == "client"
    else re.compile(r'Done \([0-9.,]+s\)! For help, type "help"')
)
fatal = re.compile(
    r"ModLoadingCrashException|ExceptionInInitializerError|"
    r"Cannot register DeferredRegister to more than one event bus|"
    r"Report saved to: .*crash-reports|Minecraft has crashed|"
    r"Failed to load datapacks|Failed to start the minecraft server|"
    r"Encountered an unexpected exception|"
    r"(?:Unable to load model|Failed to load model|Failed to bake model|"
    r"Missing texture|Missing textures|Failed to load texture|"
    r"Couldn't parse data file|Parsing error loading recipe).*slavicmyths"
    r"|slavicmyths.*(?:Failed to load model|Failed to bake model|Missing texture)",
    re.IGNORECASE,
)
console = out / "console.log"
latest = game / "logs/latest.log"

def logs():
    return "\n".join(p.read_text(encoding="utf-8", errors="replace")
                     for p in (console, latest) if p.is_file())

def check(proc):
    text = logs()
    hit = fatal.search(text)
    if hit:
        raise RuntimeError("Fatal startup/resource error: " + hit.group(0)[:400])
    if any((game / "crash-reports").glob("*.txt")):
        raise RuntimeError("Minecraft generated a crash report")
    if proc.poll() is not None:
        raise RuntimeError(f"Gradle/Minecraft exited unexpectedly: {proc.returncode}")
    return text

def terminate(proc):
    try:
        os.killpg(proc.pid, signal.SIGTERM)
    except ProcessLookupError:
        pass
    try:
        proc.wait(timeout=20)
    except subprocess.TimeoutExpired:
        pass
    # Gradle can exit before a child JVM does. Kill any remaining group members.
    try:
        os.killpg(proc.pid, signal.SIGKILL)
    except ProcessLookupError:
        pass

status = "FAIL"
detail = "unknown"
with console.open("w", encoding="utf-8") as log:
    proc = subprocess.Popen(
        ["./gradlew", "--no-daemon", "--console=plain",
         "runClient" if mode == "client" else "runServer"],
        stdout=log, stderr=subprocess.STDOUT, start_new_session=True,
    )
    try:
        deadline = time.monotonic() + 1500
        while time.monotonic() < deadline:
            if ready.search(check(proc)):
                break
            time.sleep(2)
        else:
            raise TimeoutError("No verified readiness marker after 25 minutes")
        # Require continued healthy process after readiness, rather than a transient log line.
        for _ in range(10):
            time.sleep(1)
            check(proc)
        if mode == "client":
            subprocess.run(["scrot", "--overwrite", str(out / "title-screen.png")], check=True)
            check(proc)
        status, detail = "PASS", "stable title screen" if mode == "client" else "dedicated server ready"
    except Exception as exc:
        detail = str(exc)
    finally:
        terminate(proc)
        text = logs()
        (out / "errors-and-warnings.txt").write_text(
            "\n".join(line for line in text.splitlines() if re.search(r"\b(?:ERROR|WARN|FATAL)\b", line)),
            encoding="utf-8",
        )
        (out / "result.txt").write_text(f"{mode}: {status}\n{detail}\n", encoding="utf-8")
        print(f"{mode}: {status}: {detail}", flush=True)
        if status != "PASS":
            print("\n".join(text.splitlines()[-180:]), flush=True)
if status != "PASS":
    sys.exit(1)
