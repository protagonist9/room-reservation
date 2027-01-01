import asyncio,json,subprocess,base64,urllib.request,time,shutil,os
import websockets
CH=r"C:\Program Files\Google\Chrome\Application\chrome.exe"
class Tab:
    def __init__(s,ws): s.ws=ws; s.i=0
    async def call(s,m,**p):
        s.i+=1; me=s.i; await s.ws.send(json.dumps({'id':me,'method':m,'params':p}))
        while True:
            r=json.loads(await s.ws.recv())
            if r.get('id')==me:
                if 'error' in r: raise RuntimeError(r['error'])
                return r['result']
    async def js(s,e):
        r=await s.call('Runtime.evaluate',expression=e,awaitPromise=True,returnByValue=True)
        if 'exceptionDetails' in r: raise RuntimeError(r['exceptionDetails'])
        return r['result'].get('value')
    async def go(s,u,wait=1.5):
        await s.call('Page.navigate',url=u)
        for _ in range(100):
            await asyncio.sleep(.2)
            try:
                if await s.js('document.readyState')=='complete' and await s.js('location.href')!='about:blank': break
            except RuntimeError: pass
        await asyncio.sleep(wait)
    async def view(s,w,h,scale=1.5,light=True):
        await s.call('Emulation.setDeviceMetricsOverride',width=w,height=h,deviceScaleFactor=scale,mobile=False)
        await s.call('Emulation.setEmulatedMedia',features=[{'name':'prefers-color-scheme','value':'light'}])
    async def shot(s,f,x=0,y=0,w=None,h=None):
        r=await s.call('Page.captureScreenshot',format='png',captureBeyondViewport=True,clip=dict(x=x,y=y,width=w,height=h,scale=1))
        open(f,'wb').write(base64.b64decode(r['data']))
class Chrome:
    def __init__(s,port,prof): s.port=port; s.prof=prof
    async def __aenter__(s):
        s.p=subprocess.Popen([CH,'--headless=new','--disable-gpu','--hide-scrollbars','--no-first-run',f'--remote-debugging-port={s.port}','--remote-allow-origins=*',f'--user-data-dir={s.prof}','about:blank'],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
        for _ in range(60):
            try: urllib.request.urlopen(f'http://127.0.0.1:{s.port}/json/version'); break
            except OSError: await asyncio.sleep(.25)
        return s
    async def tab(s):
        q=urllib.request.Request(f'http://127.0.0.1:{s.port}/json/new?about:blank',method='PUT'); t=json.load(urllib.request.urlopen(q))
        ws=await websockets.connect(t['webSocketDebuggerUrl'],max_size=None); k=Tab(ws); await k.call('Page.enable'); return k
    async def __aexit__(s,*a): s.p.terminate()
