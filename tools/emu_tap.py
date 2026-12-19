import subprocess,sys,re
def dump():
 subprocess.run(['adb','shell','uiautomator','dump','/sdcard/ui.xml'],capture_output=True)
 subprocess.run(['adb','pull','/sdcard/ui.xml','/tmp/ui.xml'],capture_output=True)
 return open('/tmp/ui.xml',errors='ignore').read()
def nodes(s):
 return [(m.group(1),*map(int,m.groups()[1:])) for m in re.finditer(r'text="([^"]*)"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',s)]
def tap_xy(a,b,c,d,label):
 x=(a+c)//2; y=(b+d)//2; subprocess.run(['adb','shell','input','tap',str(x),str(y)]); print('tap',label,x,y)
def tap_text(txt,last=False):
 ms=[n for n in nodes(dump()) if txt.lower() in n[0].lower()]
 print('ocorrencias',txt,len(ms))
 if not ms: print('nao-encontrado',txt); return
 n=ms[-1] if last else ms[0]; tap_xy(n[1],n[2],n[3],n[4],txt)
def tap_edit(idx):
 s=dump(); eds=re.findall(r'class="android.widget.EditText"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',s)
 if len(eds)>idx:
  a,b,c,d=map(int,eds[idx]); tap_xy(a,b,c,d,'edit'+str(idx))
 else: print('sem-edit',idx)
def texts():
 s=dump(); print('TEXTS:',' | '.join(sorted(set(re.findall(r'text="([^"]+)"',s)))[:40]))
if __name__=='__main__':
 cmd=sys.argv[1]
 if cmd=='tap': tap_text(sys.argv[2])
 elif cmd=='taplast': tap_text(sys.argv[2],True)
 elif cmd=='edit': tap_edit(int(sys.argv[2]))
 elif cmd=='texts': texts()
