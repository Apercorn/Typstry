package dev.apercorn.typstry.editor.presentation

internal fun buildTypstPreviewHtml(): String {
    return """<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <link rel="icon" href="data:,">
  <title>Typst Preview</title>
  <style>
    *{margin:0;padding:0;box-sizing:border-box}
    body{background:#fff;display:flex;flex-direction:column;align-items:center;min-height:100vh}
    #output{width:100%;padding:16px;overflow-x:auto}
    #output svg{max-width:100%;height:auto}
    #error{color:#d32f2f;padding:16px;font-family:monospace;white-space:pre-wrap;display:none}
    #loading{padding:32px;text-align:center;color:#666;font-family:sans-serif}
  </style>
</head>
<body>
<div id="loading">Loading Typst compiler...</div>
<div id="output"></div>
<div id="error"></div>

<script>
const loadingEl=document.getElementById('loading'),outputEl=document.getElementById('output'),errorEl=document.getElementById('error');
let __typstResolve;
window.__typstReady=new Promise(function(r){__typstResolve=r});
window.renderTypst=async function(m,f){
  try{
    const t=await window.__typstReady;
    loadingEl.style.display='block';outputEl.innerHTML='';errorEl.style.display='none';
    t.resetShadow();
    // Add main content at a known path under root /, then add all project files.
    // svg({mainContent}) creates /tmp/xxx.typ with root /tmp/ — then other files
    // at / are outside root and get "access denied". Explicit path + root avoids this.
    await t.addSource('/main.typ',m);
    if(f&&typeof f==='object')for(const[p,c]of Object.entries(f))try{await t.addSource('/'+p,c)}catch(e){}
    const s=await t.svg({mainFilePath:'/main.typ',root:'/'});
    outputEl.innerHTML=s;
    const e=outputEl.firstElementChild;
    if(e&&e.tagName==='svg'){
      const w=parseFloat(e.getAttribute('width')),h=parseFloat(e.getAttribute('height'));
      if(w&&h){const cw=Math.min(document.body.clientWidth-32,800);e.setAttribute('width',cw);e.setAttribute('height',h*cw/w)}
    }
  }catch(e){errorEl.textContent='Typst Error: '+(e&&e.message?e.message:String(e));errorEl.style.display='block'}
  finally{loadingEl.style.display='none'}
};
</script>

<script type="module" src="typst-bundle.js" id="typst"></script>

<script>
document.getElementById('typst').addEventListener('load',function(){
  window.${'$'}typst.setCompilerInitOptions({
    getModule:function(){return{module_or_path:'typst_ts_web_compiler_bg.wasm'}},
  });
  window.${'$'}typst.setRendererInitOptions({
    getModule:function(){return{module_or_path:'typst_ts_renderer_bg.wasm'}},
  });

  // Access model + package registry — required so the compiler can read
  // shadow files (e.g. /tmp/*.typ created by addSource) and resolve packages.
  const am = new window.TypstCompileModule.MemoryAccessModel();
  ${'$'}typst.use(window.TypstSnippet.withAccessModel(am));
  ${'$'}typst.use(window.TypstSnippet.fetchPackageRegistry(am));

  // Serve fonts from local server — no CDN fetches.
  ${'$'}typst.use(window.TypstSnippet.disableDefaultFontAssets());
  ${'$'}typst.use(window.TypstSnippet.preloadFonts([
    'fonts/DejaVuSansMono-Bold.ttf',
    'fonts/DejaVuSansMono-BoldOblique.ttf',
    'fonts/DejaVuSansMono-Oblique.ttf',
    'fonts/DejaVuSansMono.ttf',
    'fonts/LibertinusSerif-Bold.otf',
    'fonts/LibertinusSerif-BoldItalic.otf',
    'fonts/LibertinusSerif-Italic.otf',
    'fonts/LibertinusSerif-Regular.otf',
    'fonts/LibertinusSerif-Semibold.otf',
    'fonts/LibertinusSerif-SemiboldItalic.otf',
    'fonts/NewCM10-Bold.otf',
    'fonts/NewCM10-BoldItalic.otf',
    'fonts/NewCM10-Italic.otf',
    'fonts/NewCM10-Regular.otf',
    'fonts/NewCMMath-Bold.otf',
    'fonts/NewCMMath-Book.otf',
    'fonts/NewCMMath-Regular.otf',
  ]));

  __typstResolve(window.${'$'}typst);
  loadingEl.textContent='Ready';
  setTimeout(function(){loadingEl.style.display='none'},300);
});
</script>
</body>
</html>"""
}
