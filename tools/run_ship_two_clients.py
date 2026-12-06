"""Launch visible Java QA clients on the normal desktop, without cursor capture.
Run exportShipProbeLaunch sequentially before using this runner.
"""
import ctypes,json,os,subprocess,time,msvcrt,shutil,sys
from ctypes import wintypes
from pathlib import Path
import nbtlib
ROOT=Path(__file__).resolve().parents[1]
launch=json.loads((ROOT/'work/probe-launch.json').read_text(encoding='utf-8-sig'))
if not any('ship_client_safety%%' in value for value in launch['jvmArgs']):
 raise RuntimeError('Export the visible-client safety mod before launching; cursor capture must be blocked')
OUT=ROOT/'work/two-client-results'/time.strftime('%Y%m%d-%H%M%S');OUT.mkdir(parents=True)
kernel=ctypes.WinDLL('kernel32',use_last_error=True)
class STARTUPINFO(ctypes.Structure):
 _fields_=[('cb',wintypes.DWORD),('lpReserved',wintypes.LPWSTR),('lpDesktop',wintypes.LPWSTR),('lpTitle',wintypes.LPWSTR),('dwX',wintypes.DWORD),('dwY',wintypes.DWORD),('dwXSize',wintypes.DWORD),('dwYSize',wintypes.DWORD),('dwXCountChars',wintypes.DWORD),('dwYCountChars',wintypes.DWORD),('dwFillAttribute',wintypes.DWORD),('dwFlags',wintypes.DWORD),('wShowWindow',wintypes.WORD),('cbReserved2',wintypes.WORD),('lpReserved2',ctypes.c_void_p),('hStdInput',wintypes.HANDLE),('hStdOutput',wintypes.HANDLE),('hStdError',wintypes.HANDLE)]
class PI(ctypes.Structure):
 _fields_=[('hProcess',wintypes.HANDLE),('hThread',wintypes.HANDLE),('dwProcessId',wintypes.DWORD),('dwThreadId',wintypes.DWORD)]
kernel.CreateProcessW.argtypes=[wintypes.LPCWSTR,wintypes.LPWSTR,ctypes.c_void_p,ctypes.c_void_p,wintypes.BOOL,wintypes.DWORD,ctypes.c_void_p,wintypes.LPCWSTR,ctypes.POINTER(STARTUPINFO),ctypes.POINTER(PI)];kernel.CreateProcessW.restype=wintypes.BOOL
kernel.WaitForSingleObject.argtypes=[wintypes.HANDLE,wintypes.DWORD];kernel.GetExitCodeProcess.argtypes=[wintypes.HANDLE,ctypes.POINTER(wintypes.DWORD)];kernel.TerminateProcess.argtypes=[wintypes.HANDLE,wintypes.UINT];kernel.CloseHandle.argtypes=[wintypes.HANDLE]
processes=[]
java=Path(os.environ['JAVA_HOME'])/'bin/javaw.exe'
base=(ROOT/'build/moddev/ocean26ClientProbeRunProgramArgs.txt').read_text(encoding='utf-8')
base=base.split('# User Supplied Program Arguments')[0]
profiles={}
voyage=len(sys.argv)>1 and sys.argv[1]=="voyage"
respawn=len(sys.argv)>1 and sys.argv[1]=="respawn"
start_class=3 if '--iv-only' in sys.argv else 0
def start(role):
 profile=OUT/role;profile.mkdir();profiles[role]=profile
 (profile/'options.txt').write_text('lang:ru_ru\nsoundCategory_master:0.1\npauseOnLostFocus:false\nfullscreen:false\nrenderDistance:6\nsimulationDistance:5\nguiScale:2\nmaxFps:45\ntutorialStep:none\n',encoding='utf-8')
 if role in {'host','visual'}:
  world=profile/'saves/ShipTwoClientQA';shutil.copytree(ROOT/'run-ocean26-20261108/world',world,ignore=shutil.ignore_patterns('session.lock'))
  file=nbtlib.load(world/'level.dat');file['Data']['GameType']=nbtlib.Int(1);file['Data']['allowCommands']=nbtlib.Byte(1)
  if 'Player' in file['Data']:del file['Data']['Player']
  file.save()
 program=base+'\n--username\n'+('ShipQAHost' if role=='host' else 'ShipQASecond')+'\n--width\n960\n--height\n640\n'
 if role in {'host','visual'}:program+='--quickPlaySingleplayer\nShipTwoClientQA\n'
 program_file=profile/'program-args.txt';program_file.write_text(program,encoding='utf-8')
 args=[str(java),*launch['jvmArgs'],'-Xmx3G','-XX:ActiveProcessorCount=2','-Dshipqa.role='+('' if role=='visual' else role),'-Dshipqa.voyage='+str(voyage).lower(),'-Dshipqa.respawn='+str(respawn).lower(),'-Dshipqa.visual='+str(role=='visual' and not respawn).lower(),'-Dshipqa.isolated=true','-Dshipqa.visible=true','-Dshipqa.startClass='+str(start_class),'-Dshipqa.output='+str(OUT),'-cp',launch['classpath'],launch['mainClass'],'@'+str(program_file)]
 log=open(profile/'client.log','wb');null=open(os.devnull,'rb')
 for file in [log,null]:os.set_handle_inheritable(msvcrt.get_osfhandle(file.fileno()),True)
 info=STARTUPINFO();info.cb=ctypes.sizeof(info);info.dwFlags=0x100;info.hStdInput=msvcrt.get_osfhandle(null.fileno());info.hStdOutput=msvcrt.get_osfhandle(log.fileno());info.hStdError=info.hStdOutput
 process=PI();command=ctypes.create_unicode_buffer(subprocess.list2cmdline(args))
 if not kernel.CreateProcessW(str(java),command,None,None,True,0,None,str(profile),ctypes.byref(info),ctypes.byref(process)):raise ctypes.WinError(ctypes.get_last_error())
 log.close();null.close();processes.append((role,process));print(f'{role}_pid={process.dwProcessId} output={OUT}',flush=True)
 return process
try:
 visual=len(sys.argv)>1 and sys.argv[1] in {'visual','respawn'}
 launched=time.monotonic();host=start('visual' if visual else 'host');deadline=launched+(1800 if voyage else 720)
 if not visual:
  while not (OUT/'listening.txt').exists():
   if kernel.WaitForSingleObject(host.hProcess,500)==0:raise RuntimeError('Host exited before listening; inspect '+str(OUT))
   startup_log=(OUT/'host/client.log').read_text(encoding='utf-8',errors='replace')
   if 'Mod loading has failed' in startup_log:raise RuntimeError('Visible QA mod loading failed; closing own test window')
   if time.monotonic()>deadline:raise TimeoutError('Host startup timeout')
  print('Host listening; observing five-minute launch interval before guest',flush=True)
  while time.monotonic()<launched+300:
   if kernel.WaitForSingleObject(host.hProcess,500)==0:raise RuntimeError('Host exited before guest launch')
  guest=start('guest')
 while any(kernel.WaitForSingleObject(p.hProcess,500)!=0 for _,p in processes):
  if time.monotonic()>deadline:raise TimeoutError('Isolated test timeout')
 results={}
 for role,process in processes:
  code=wintypes.DWORD();kernel.GetExitCodeProcess(process.hProcess,ctypes.byref(code));marker=OUT/('respawn-result.txt' if respawn else role+'-result.txt');result=marker.read_text() if marker.exists() else 'MISSING'
  results[role]={'exit':code.value,'scenario':result};print(role,results[role],flush=True)
 (OUT/'result.json').write_text(json.dumps(results,indent=2),encoding='utf-8')
 if visual and not respawn and all(r['exit']==0 and r['scenario'].startswith('PASS ') for r in results.values()):
  frames=(OUT/'frames.txt').read_text().splitlines()
  assert len(frames)==96 and all((profiles['visual']/'screenshots'/line.split(' ')[0]).is_file() for line in frames),'Missing actual screenshot files'
 if not all(r['exit']==0 and r['scenario'].startswith('PASS ') for r in results.values()):raise RuntimeError('Two-client proof failed: '+str(OUT))
finally:
 for _,process in processes:
  if kernel.WaitForSingleObject(process.hProcess,0)!=0:kernel.TerminateProcess(process.hProcess,2)
  kernel.CloseHandle(process.hThread);kernel.CloseHandle(process.hProcess)
