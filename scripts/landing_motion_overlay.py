"""SPDX-License-Identifier: AGPL-3.0-only
Copyright © 2027 AIO — https://aio.sdev.ch/
Apply consumer motion scenes to the validated landing only.
"""
from pathlib import Path
import re

def apply(root):
    root=Path(root)
    page=root/'index.html'
    html=page.read_text(encoding='utf-8')
    # Hero: selected media, not another clock. Preserve legacy test hooks and logo.
    hero='''<g id="hero-time" transform="translate(260 210)" fill="none" stroke="currentColor"><rect x="-96" y="-68" width="192" height="136" rx="18" fill="var(--bg)" stroke-width="1.5"/><rect x="-82" y="-54" width="164" height="88" rx="10" fill="var(--surface)" stroke-opacity=".3"/><path id="hero-hand" d="M-13-32 23-10-13 12Z" fill="currentColor" stroke="none"/><path d="M-71 50h142" stroke-opacity=".22" stroke-width="3" stroke-linecap="round"/><path d="M-71 50h52" stroke-width="3" stroke-linecap="round"/><circle cx="-19" cy="50" r="4" fill="currentColor"/></g>'''
    html,n=re.subn(r'<g id="hero-time".*?</g>(?=<g id="hero-identity-film")',hero,html,count=1,flags=re.S);assert n==1
    # Attention: recognizable interruptions leave; selected media and useful status remain.
    attention=['''<div class="calm-art" aria-hidden="true"><svg class="attention-film" viewBox="0 0 480 320" fill="none" xmlns="http://www.w3.org/2000/svg"><g stroke="currentColor" stroke-width="1.35" stroke-linejoin="round"><rect x="145" y="16" width="190" height="288" rx="28" fill="var(--surface)"/><path d="M220 30h40" stroke-linecap="round" stroke-width="3" opacity=".4"/><g class="quiet-library"><rect x="160" y="56" width="160" height="108" rx="12" fill="var(--bg)"/><path d="M160 139l47-37 32 27 30-18 51 41v12H160Z" fill="currentColor" fill-opacity=".12" stroke="none"/><circle cx="286" cy="83" r="10" fill="currentColor" fill-opacity=".16" stroke="none"/><circle cx="240" cy="110" r="21" fill="var(--bg)"/><path d="M234 99l16 11-16 11Z" fill="currentColor" stroke="none"/><path d="M165 180h115m-115 11h70" stroke-linecap="round" opacity=".55"/><path d="M165 206h150" stroke-opacity=".15" stroke-width="3" stroke-linecap="round"/><path d="M165 206h58" stroke-width="3" stroke-linecap="round"/><g class="quiet-essential"><rect x="160" y="228" width="160" height="44" rx="11" fill="var(--bg)"/><circle cx="181" cy="250" r="10"/><path d="m176 250 4 4 7-8" stroke-width="1.9" stroke-linecap="round"/><path d="M199 245h92m-92 10h65" opacity=".55" stroke-linecap="round"/></g></g>''']
    symbols=['<path d="M-5 5h10l-2-5v-4a3 3 0 0 0-6 0v4zM-2 8h4"/>','<path d="M-7-4h14v9H-2l-4 3v-3h-1z"/>','<path d="M-6-5h12v10H-6zM-2-1l4 2-4 2z"/>','<path d="M-6-4h12v8H-6zM-3 0h6"/>','<path d="M-5 0l4 4 7-8"/>','<path d="M0-6v12M-6 0H6"/>']
    for i,(x,y) in enumerate([(24,48),(244,76),(12,123),(256,153),(30,208),(244,240)]):
        attention.append(f'<g class="quiet-notice" data-x="{x}" data-y="{y}" data-side="{-1 if i%2==0 else 1}" data-index="{i}" transform="translate({x} {y})" opacity="0"><rect width="208" height="43" rx="9" fill="var(--bg)"/><g transform="translate(22 21)" stroke-linecap="round" stroke-linejoin="round">{symbols[i]}</g><path d="M42 15h91m-91 12h135" stroke-linecap="round" opacity=".5"/><circle cx="192" cy="10" r="4" fill="currentColor" stroke="none"/></g>')
    attention.append('''</g></svg><p class="quiet-caption" data-copy="quietCaption">Your choice. At your own pace.</p></div>''')
    html,n=re.subn(r'<div class="calm-art" aria-hidden="true">.*?</div>(?=<div class="calm-copy">)',''.join(attention),html,count=1,flags=re.S);assert n==1
    art='''<div class="download-art" aria-hidden="true"><svg class="download-film" viewBox="0 0 420 320" fill="none" xmlns="http://www.w3.org/2000/svg"><defs><radialGradient id="dl-halo"><stop stop-color="currentColor" stop-opacity=".09"/><stop offset="1" stop-color="currentColor" stop-opacity="0"/></radialGradient></defs><ellipse cx="210" cy="160" rx="204" ry="150" fill="url(#dl-halo)"/><g stroke="currentColor" stroke-opacity=".13"><ellipse cx="210" cy="160" rx="184" ry="132"/><ellipse cx="210" cy="160" rx="150" ry="106" stroke-dasharray="2 7"/></g><g stroke="currentColor" stroke-width="1.4" stroke-linejoin="round" stroke-linecap="round"><g class="download-route" data-device="android"><path pathLength="1" d="M166 161H91V78H76" stroke-dasharray="1"/><path pathLength="1" d="M166 161H91V252H76" stroke-dasharray="1"/></g><g class="download-route" data-device="windows"><path pathLength="1" d="M254 161H330V82H344" stroke-dasharray="1"/></g><g class="download-route" data-device="web"><path pathLength="1" d="M254 161H330V246H344" stroke-dasharray="1"/></g><g class="download-device" data-device="android" data-cx="53" data-cy="78"><rect x="30" y="35" width="46" height="86" rx="9" fill="var(--bg)"/><path d="M45 44h16M45 111h16" stroke-opacity=".45"/><path d="M47 66l17 11-17 11Z" fill="currentColor" stroke="none"/></g><g class="download-device" data-device="android" data-cx="61" data-cy="252"><rect x="12" y="222" width="98" height="57" rx="6" fill="var(--bg)"/><path d="M61 279v9m-17 0h34"/><path d="M53 239l19 12-19 12Z" fill="currentColor" stroke="none"/></g><g class="download-device" data-device="windows" data-cx="358" data-cy="78"><rect x="309" y="42" width="99" height="64" rx="6" fill="var(--bg)"/><path d="M358 106v11m-24 0h48"/><path d="M344 62h12v12h-12zm15 0h12v12h-12zm-15 15h12v12h-12zm15 0h12v12h-12z" fill="currentColor" stroke="none"/></g><g class="download-device" data-device="web" data-cx="360" data-cy="246"><circle cx="360" cy="246" r="41" fill="var(--bg)"/><ellipse cx="360" cy="246" rx="17" ry="41"/><path d="M319 246h82M327 222h66M327 270h66"/></g><g class="package-mark" transform="translate(210 160)"><rect x="-48" y="-48" width="96" height="96" rx="23" fill="var(--bg)" stroke-width="1.5"/><g transform="translate(-36 -36) scale(.56)" stroke-width="12" stroke-linejoin="round" stroke-linecap="round"><path d="M32,33 L82,33 Q99,33,99,48 Q99,55,91,61 L61,82"/><path d="M96,95 L46,95 Q29,95,29,80 Q29,73,37,67 L67,46"/></g></g></g></svg></div>'''
    html,n=re.subn(r'<div class="download-art" aria-hidden="true">.*?</div>(?=<div class="download-actions">)',art,html,count=1,flags=re.S);assert n==1
    html=html.replace('</body>','<script src="landing-motion.js"></script></body>',1)
    page.write_text(html,encoding='utf-8')
    front=root/'front.js';js=front.read_text(encoding='utf-8')
    # The legacy hero already follows its own section scroll. Keep that timing
    # and the existing 4-scene manifesto. Remove the unrelated clock rotation.
    js=js.replace("heroHand.setAttribute('transform','rotate('+(-45*q-65*(1-arrival)).toFixed(2)+')');","")
    # Use outward displacement and a finite transition from media to identity.
    js=js.replace('mix(mix(218,166,arrival),124,q)','mix(mix(218,166,arrival),226,q)')
    js=re.sub(r"\nif\(document\.body\.dataset\.frontPage==='landing'\)\{const d=document\.getElementById\('download'\);if\(d&&'IntersectionObserver' in window\).*?\n","\n",js,count=1)
    front.write_text(js,encoding='utf-8')
    css=root/'front.css'
    css.write_text(css.read_text(encoding='utf-8')+'''
/* Local, reversible viewport scenes. Override previous timed artwork only. */
#attention .attention-film,#download .download-film{display:block;width:100%;height:auto;max-height:min(44svh,380px);overflow:hidden}
#attention .calm-art,#download .download-art{align-self:start;max-width:460px}
#attention .quiet-notice,#attention.entered .quiet-notice,#attention .quiet-library,#attention.entered .quiet-library,#download .package-mark,#download.download-entered .package-mark{animation:none!important;transform:none;opacity:1;transition:none}
#attention .quiet-notice{opacity:0}
#attention .attention-film[data-progress] .quiet-notice{opacity:var(--notice-opacity,0)}
#download .download-film .package-mark{transform:translate(210px,160px)}
#download .download-film .download-device,#download .download-film .download-route{transition:opacity .22s ease}
@media(min-width:651px){#download{min-height:100svh;padding-bottom:clamp(64px,20svh,200px)}#download .download-art{position:sticky;top:calc(80px + 4vh)}}
@media(max-width:650px){#download .download-art{max-width:290px}#attention .calm-art{max-width:360px}}
@media(prefers-reduced-motion:reduce){#download .download-film *{transition:none!important}}
''',encoding='utf-8')
    # Default static SVGs remain meaningful if scripting fails.
    (root/'landing-motion.js').write_text(MOTION,encoding='utf-8')

MOTION=r"""
/* SPDX-License-Identifier: AGPL-3.0-only
 * Copyright © 2027 AIO — https://aio.sdev.ch/ */
'use strict';
(()=>{
 const quiet=document.querySelector('.attention-film'),art=document.querySelector('.download-film');
 if(!quiet||!art)return;
 const reduced=matchMedia('(prefers-reduced-motion: reduce)');
 const clamp=x=>Math.max(0,Math.min(1,x)),ease=x=>x*x*(3-2*x);
 const fmt=x=>Number(x).toFixed(3);
 // Progress is sampled from the actual artwork's viewport position. It is
 // reversible, deterministic and independent of elapsed time or global scroll.
 // Complete while the center remains visible, not after it leaves the screen.
 function progress(svg){
  if(reduced.matches)return 1;
  const r=svg.getBoundingClientRect(),h=innerHeight;
  return clamp((h*.86-(r.top+r.height/2))/Math.max(1,h*.46));
 }
 let frame=0,focusPlatform='',lastQuiet=-1,lastArt=-1,lastPlatform='';
 const notices=[...quiet.querySelectorAll('.quiet-notice')],devices=[...art.querySelectorAll('.download-device')],routes=[...art.querySelectorAll('.download-route')];
 const menus=[...document.querySelectorAll('#download .platform-choice')],web=document.querySelector('#download .web-launch');
 function selected(){return focusPlatform||menus.find(x=>x.open)?.dataset.platform||'';}
 function paint(){
  frame=0;const a=progress(quiet),d=progress(art),platform=selected();
  if(a!==lastQuiet){
   quiet.dataset.progress=fmt(a);
   for(const n of notices){
    const i=Number(n.dataset.index),q=ease(clamp((a-.07-i*.055)/.57));
    n.setAttribute('transform','translate('+fmt(Number(n.dataset.x)+Number(n.dataset.side)*125*q)+' '+fmt(Number(n.dataset.y)-20*q)+')');
    n.style.setProperty('--notice-opacity',fmt(1-q));
   }
   quiet.querySelector('.quiet-library').style.opacity=fmt(.65+.35*ease(a));
   lastQuiet=a;
  }
  if(d!==lastArt||platform!==lastPlatform){
   const p=platform?1:ease(d);art.dataset.progress=fmt(d);art.dataset.platform=platform||'all';
   for(const group of devices){
    const active=!platform||group.dataset.device===platform,scale=.72+.28*p;
    const x=Number(group.dataset.cx),y=Number(group.dataset.cy),dx=(210-x)*.27*(1-p),dy=(160-y)*.27*(1-p);
    group.setAttribute('transform','translate('+fmt(dx+x*(1-scale))+' '+fmt(dy+y*(1-scale))+') scale('+fmt(scale)+')');
    group.style.opacity=fmt((.08+.92*p)*(active?1:.22));
   }
   for(const route of routes){
    const active=!platform||route.dataset.device===platform;
    route.style.opacity=fmt(active?.76:.12);
    for(const path of route.querySelectorAll('path'))path.setAttribute('stroke-dashoffset',fmt(1-p));
   }
   lastArt=d;lastPlatform=platform;
  }
 }
 function schedule(){if(!frame)frame=requestAnimationFrame(paint);}
 for(const m of menus)m.addEventListener('toggle',schedule);
 web.addEventListener('pointerenter',()=>{focusPlatform='web';schedule()});
 web.addEventListener('pointerleave',()=>{if(document.activeElement!==web)focusPlatform='';schedule()});
 web.addEventListener('focus',()=>{focusPlatform='web';schedule()});
 web.addEventListener('blur',()=>{focusPlatform='';schedule()});
 addEventListener('scroll',schedule,{passive:true});addEventListener('resize',schedule,{passive:true});reduced.addEventListener?.('change',schedule);
 schedule();
})();
"""
