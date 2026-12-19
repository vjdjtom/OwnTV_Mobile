import subprocess,sys,re,time
def dump():
 subprocess.run(['adb','shell','uiautomator','dump','/sdcard/ui.xml'],capture_output=True)
 subprocess.run(['adb','pull','/sdcard/ui.xml','/tmp/ui.xml'],capture_output=True)
 return open('/tmp/ui.xml',errors='ignore').read()
def tap_text(txt):
 s=dump()
 for m in re.finditer(r'text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',s):
  if txt.lower() in m.group(1).lower():
   x=(int(m.group(2))+int(m.group(4)))//2; y=(int(m.group(3))+int(m.group(5)))//2
   subprocess.run(['adb','shell','input','tap',str(x),str(y)]); print('tap',txt,x,y); return True
 print('nao-encontrado',txt); return False
def tap_edit(idx):
 s=dump(); eds=re.findall(r'class="android.widget.EditText"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',s)
 if len(eds)>idx:
  a,b,c,d=map(int,eds[idx]); x=(a+c)//2; y=(b+d)//2
  subprocess.run(['adb','shell','input','tap',str(x),str(y)]); print('tap-edit',idx,x,y); return True
 print('sem-edit',idx); return False
def texts():
 s=dump(); print('TEXTS:', ' | '.join(sorted(set(re.findall(r'text="([^"]+)"',s)))[:40]))
if __name__=='__main__':
 cmd=sys.argv[1]
 if cmd=='tap': tap_text(sys.argv[2])
 elif cmd=='taplast':
  s=dump(); ms=[m for m in re.finditer(r'text="([^"]*)"[^>]*bounds="\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]"',s) if sys.argv[2].lower() in m.group(1).lower()]
  print('ocorrencias',len(ms))
  m=ms[-1] if ms else None
  subprocess.run(['adb','shell','input','tap',str((int(m.group(2))+int(m.group(4)))//2),str((int(m.group(3))+int(m.group(5)))//2)]) if m else print('nao-encontrado')
 elif cmd=='edit': tap_edit(int(sys.argv[2]))
 elif cmd=='texts': texts()
