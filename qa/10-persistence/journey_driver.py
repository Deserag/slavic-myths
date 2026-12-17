#!/usr/bin/env python3
"""Two actual client processes; resume only a verified checkpoint in this new QA directory."""
import json
import pathlib
import subprocess
import sys
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import run

def main():
    directory=(run.ROOT / sys.argv[1]).resolve()
    if not directory.is_relative_to(run.OUT.resolve()) or directory==run.OUT.resolve() or directory.exists():
        raise SystemExit("Refusing non-new QA directory")
    common=["--max-workers=1","-Dorg.gradle.jvmargs=-Xmx1280m -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8",
            "-PwithoutJei","-I","tools/end-gallery/gallery.init.gradle","-PjourneyQa","-PendGalleryDir="+str(directory)]
    def launch(extra):
        cmd=run.gradle(*common,*extra,"runClient")
        return subprocess.call(run.launch_command(cmd,run.os.name=="nt"),cwd=run.ROOT)
    print("JOURNEY_DRIVER first process",flush=True)
    code=launch([])
    if code:
        return code
    d=json.loads((directory/"journey-checkpoint.json").read_text(encoding="utf-8"))
    report=json.loads((directory/"journey.json").read_text(encoding="utf-8"))
    if ([(r["stage"],r["ticks"]) for r in d["stages"]]!=[("swim",600),("run",600),("flight",600),("soak",6000)]
            or report["complete"] or report.get("error")
            or not (directory/"saves/JourneyQa/level.dat").is_file()
            or not (directory/"journey.jfr").stat().st_size):
        raise SystemExit("Incomplete first-process checkpoint")
    print("JOURNEY_DRIVER first JVM exited, saved world present; launching second JVM",flush=True)
    return launch(["-PjourneyResume"])

if __name__=="__main__":
    sys.exit(main())
