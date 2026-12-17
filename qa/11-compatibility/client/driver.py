#!/usr/bin/env python3
"""Join a real server with or without JEI; validate runtime recipe categories."""
import pathlib,sys,subprocess
ROOT=pathlib.Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/"qa/09-multiplayer"))
import driver as d
d.RUN=ROOT/"qa/output/compat-client"

def main():
    root=d.RUN;sdir=root/"server";sdir.mkdir(parents=True,exist_ok=True)
    if (sdir/"world").exists():raise RuntimeError("Refusing reused world")
    (sdir/"eula.txt").write_text("eula=true\n")
    (sdir/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=25579\nonline-mode=false\nlevel-type=minecraft:flat\ngenerate-structures=false\ndifficulty=peaceful\nview-distance=2\nsimulation-distance=2\n")
    p=root/"a";p.mkdir(exist_ok=True)
    (p/"options.txt").write_text("onboardAccessibility:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:20\npauseOnLostFocus:false\n")
    s=d.start_server("compat");a=d.client("A","compat-client")
    result=root/"result.txt"
    d.wait("compat client result",result.is_file,[s,a],seconds=600)
    if a.wait(timeout=120)!=0:raise RuntimeError("client exit failed")
    s.stdin.write(b"stop\n");s.stdin.flush()
    if s.wait(timeout=120)!=0:raise RuntimeError("server exit failed")
    print("COMPAT_CLIENT_RECEIPT",result.read_text(),flush=True)
    if not result.read_text().startswith("PASS "):raise RuntimeError("compatibility check failed")

if __name__=="__main__":
    try:main()
    except BaseException:
        d.diagnostics()
        raise
    finally:
        for label,p in reversed(d.children):
            if p.poll() is None:
                if label.endswith("-server"):
                    try:p.stdin.write(b"stop\n");p.stdin.flush();p.wait(timeout=20)
                    except (OSError,subprocess.TimeoutExpired):pass
                if p.poll() is None:
                    p.terminate()
                    try:p.wait(timeout=15)
                    except subprocess.TimeoutExpired:p.kill();p.wait()
        for stream in d.streams:stream.close()
