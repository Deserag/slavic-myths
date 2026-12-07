"""Launch the disposable Minecraft probe on a private Windows desktop.

Never calls SwitchDesktop or sends input to the user's active desktop.
"""
import ctypes
import os
import subprocess
import sys
from ctypes import wintypes

raise SystemExit("Hidden-desktop launches were retired at the owner's request. Use the visible QA runner after agreeing the launch time.")

user32 = ctypes.WinDLL("user32", use_last_error=True)
kernel32 = ctypes.WinDLL("kernel32", use_last_error=True)

class STARTUPINFO(ctypes.Structure):
    _fields_ = [("cb", wintypes.DWORD), ("lpReserved", wintypes.LPWSTR),
                ("lpDesktop", wintypes.LPWSTR), ("lpTitle", wintypes.LPWSTR),
                ("dwX", wintypes.DWORD), ("dwY", wintypes.DWORD),
                ("dwXSize", wintypes.DWORD), ("dwYSize", wintypes.DWORD),
                ("dwXCountChars", wintypes.DWORD), ("dwYCountChars", wintypes.DWORD),
                ("dwFillAttribute", wintypes.DWORD), ("dwFlags", wintypes.DWORD),
                ("wShowWindow", wintypes.WORD), ("cbReserved2", wintypes.WORD),
                ("lpReserved2", ctypes.c_void_p), ("hStdInput", wintypes.HANDLE),
                ("hStdOutput", wintypes.HANDLE), ("hStdError", wintypes.HANDLE)]

class PROCESS_INFORMATION(ctypes.Structure):
    _fields_ = [("hProcess", wintypes.HANDLE), ("hThread", wintypes.HANDLE),
                ("dwProcessId", wintypes.DWORD), ("dwThreadId", wintypes.DWORD)]

user32.CreateDesktopW.argtypes = [wintypes.LPCWSTR, wintypes.LPCWSTR,
    ctypes.c_void_p, wintypes.DWORD, wintypes.DWORD, ctypes.c_void_p]
user32.CreateDesktopW.restype = wintypes.HANDLE
kernel32.CreateProcessW.argtypes = [wintypes.LPCWSTR, wintypes.LPWSTR,
    ctypes.c_void_p, ctypes.c_void_p, wintypes.BOOL, wintypes.DWORD,
    ctypes.c_void_p, wintypes.LPCWSTR, ctypes.POINTER(STARTUPINFO),
    ctypes.POINTER(PROCESS_INFORMATION)]
kernel32.CreateProcessW.restype = wintypes.BOOL
kernel32.WaitForSingleObject.argtypes = [wintypes.HANDLE, wintypes.DWORD]
kernel32.GetExitCodeProcess.argtypes = [wintypes.HANDLE, ctypes.POINTER(wintypes.DWORD)]

desktop = user32.CreateDesktopW("SlavicMythsShipQA", None, None, 0, 0x01FF, None)
if not desktop:
    raise ctypes.WinError(ctypes.get_last_error())
startup = STARTUPINFO()
startup.cb = ctypes.sizeof(startup)
startup.lpDesktop = "SlavicMythsShipQA"
process = PROCESS_INFORMATION()
world = sys.argv[1] if len(sys.argv) > 1 else "Ocean26IsolatedQA"
if not world.isalnum():
    raise ValueError("Probe world name must be alphanumeric")
allowed = {"main": "", "modular": "-Pocean26ModularVisualProbe",
           "visual": "-Pocean26VisualProbe",
           "modularvisual": "-Pocean26ModularVisualProbe -Pocean26VisualProbe",
           "longforward": "-Pocean26ModularVisualProbe -Pocean26LongForwardProbe",
           "nativelongforward": "-Pocean26LongForwardProbe",
           "save": "-Pocean26SaveMovingProbe", "reload": "-Pocean26ReloadProbe",
           "modularsave": "-Pocean26ModularVisualProbe -Pocean26SaveMovingProbe",
           "hold": "-Pocean26HoldProbe", "reverse": "-Pocean26ReverseProbe",
           "saileditor": "-PshipSailPreview -PshipPatternPreview",
           "camera": "-Pocean26ModularVisualProbe -Pocean26CameraProbe",
           "cameramatrix": "-Pocean26ModularVisualProbe -Pocean26CameraProbe -Pocean26CameraMatrixProbe"}
mode = sys.argv[2] if len(sys.argv) > 2 else "main"
if mode not in allowed:
    raise ValueError("Unknown probe mode")
ship_class = sys.argv[3] if len(sys.argv) > 3 else "MEDIUM"
if ship_class not in {"SMALL", "MEDIUM", "LARGE", "LARGEST"}:
    raise ValueError("Unknown ship class")
command = ('cmd.exe /d /s /c "gradlew.bat runOcean26ClientProbe '
           f'-Pocean26ClientProbe {allowed[mode]} -Pocean26ProbeWorld={world} '
           f'-Pocean26ShipClass={ship_class} '
           '--offline > run-ocean26-client\\isolated-probe.log 2>&1"')
if mode in {"camera", "cameramatrix"}:
    command = command.replace("--offline", "--no-daemon --offline")
if mode == "saileditor":
    command = ('cmd.exe /d /s /c "gradlew.bat runShipyardPreview '
               '-Pocean26ClientProbe -PshipSailPreview -PshipPatternPreview -PwithoutJei '
               '--no-daemon --offline > run-shipyard-preview-20261202\\isolated-probe.log 2>&1"')
marker = os.path.join(os.getcwd(), "run-shipyard-preview-20261202", "shipyard-preview-result.txt") if mode == "saileditor" else os.path.join(os.getcwd(), "run-ocean26-client", "ocean26-probe-result.txt")
os.makedirs(os.path.dirname(marker), exist_ok=True)
exit_marker = os.path.join(os.path.dirname(marker), "shipyard-client-exit-result.txt" if mode == "saileditor" else "ocean26-client-exit-result.txt")
with open(marker, "w", encoding="utf-8") as file:
    file.write("RUNNING isolated client; orderly exit not yet verified")
if mode in {"saileditor", "camera", "cameramatrix"}:
    with open(exit_marker, "w", encoding="utf-8") as file:
        file.write("RUNNING isolated client; orderly exit not yet verified")
buffer = ctypes.create_unicode_buffer(command)
if not kernel32.CreateProcessW(None, buffer, None, None, False, 0,
                              None, os.getcwd(), ctypes.byref(startup),
                              ctypes.byref(process)):
    raise ctypes.WinError(ctypes.get_last_error())
print(f"private_desktop=SlavicMythsShipQA pid={process.dwProcessId}", flush=True)
wait_result = kernel32.WaitForSingleObject(process.hProcess, 600000 if mode in {"saileditor", "camera", "cameramatrix"} else 0xFFFFFFFF)
if wait_result == 0x102 and mode in {"saileditor", "camera", "cameramatrix"}:
    # This root handle was created above with --no-daemon; only its own
    # private probe tree is terminated, never a user's active client.
    subprocess.run(["taskkill", "/PID", str(process.dwProcessId), "/T", "/F"], check=False)
    with open(marker, "a", encoding="utf-8") as file:
        file.write("\nFAIL isolated client timeout: orderly exit not verified")
    with open(exit_marker, "w", encoding="utf-8") as file:
        file.write("FAIL isolated client timeout: orderly exit not verified\n")
    raise SystemExit(1)
exit_code = wintypes.DWORD()
kernel32.GetExitCodeProcess(process.hProcess, ctypes.byref(exit_code))
kernel32.CloseHandle.argtypes = [wintypes.HANDLE]
user32.CloseDesktop.argtypes = [wintypes.HANDLE]
kernel32.CloseHandle(process.hThread)
kernel32.CloseHandle(process.hProcess)
user32.CloseDesktop(desktop)
print(f"probe_exit={exit_code.value}", flush=True)
marker = os.path.join(os.getcwd(), "run-shipyard-preview-20261202", "shipyard-preview-result.txt") if mode == "saileditor" else os.path.join(os.getcwd(), "run-ocean26-client", "ocean26-probe-result.txt")
result = open(marker, encoding="utf-8").read().strip() if os.path.isfile(marker) else "MISSING"
print(f"probe_result={result}", flush=True)
if mode in {"saileditor", "camera", "cameramatrix"}:
    final_result = ("PASS orderly client shutdown; " + result) if exit_code.value == 0 and result.startswith("PASS ") else ("FAIL client exit=" + str(exit_code.value) + "; scenario=" + result)
    with open(exit_marker, "w", encoding="utf-8") as file:
        file.write(final_result + "\n")
sys.exit(exit_code.value if exit_code.value else (0 if result.startswith("PASS ") else 1))
