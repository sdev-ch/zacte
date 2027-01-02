"""SPDX-License-Identifier: AGPL-3.0-only
Copyright © 2027 AIO — https://aio.sdev.ch/
Consumer editorial pass after the validated runtime and local motion overlays.
"""
import json,re
from pathlib import Path

COPY = {"en":["The end of endless.","No mandatory account. No ads added by Zacte.","Project status","Verified Web preview","Native builds passed; new installer distribution awaits license review.","Physical devices: successful phone and TV use reported by the project owner; detailed independent acceptance remains open.","Real product recordings","What does zacte mean?"],"fr":["La fin du sans-fin.","Pas de compte obligatoire. Aucune publicité ajoutée par Zacte.","État du projet","Preview Web validée","Compilations natives réussies ; la nouvelle distribution attend la revue des licences.","Appareils physiques : utilisation réussie sur téléphone et TV rapportée par le porteur du projet ; validation indépendante détaillée encore ouverte.","Vidéos réelles du produit","Que signifie zacter ?"],"de":["Das Ende des Endlosen.","Kein Pflichtkonto. Keine von Zacte hinzugefügte Werbung.","Projektstatus","Web-Vorschau geprüft","Native Builds erfolgreich; neue Installationsdateien warten auf die Lizenzprüfung.","Geräte: erfolgreiche Nutzung auf Telefon und TV vom Projektinhaber gemeldet; unabhängige Abnahme noch offen.","Echte Produktaufnahmen","Was bedeutet zacte?"],"es":["El fin de lo infinito.","Sin cuenta obligatoria. Sin publicidad añadida por Zacte.","Estado del proyecto","Vista previa web validada","Compilaciones nativas correctas; la nueva distribución espera la revisión de licencias.","Dispositivos: el responsable informa de uso correcto en móvil y TV; falta validación independiente detallada.","Grabaciones reales del producto","¿Qué significa zacte?"],"pt":["O fim do infinito.","Sem conta obrigatória. Sem publicidade adicionada pelo Zacte.","Estado do projeto","Prévia Web validada","Compilações nativas concluídas; nova distribuição aguarda revisão de licenças.","Dispositivos: uso em telefone e TV relatado pelo responsável; validação independente detalhada pendente.","Gravações reais do produto","O que significa zacte?"],"it":["La fine dell’infinito.","Nessun account obbligatorio. Nessuna pubblicità aggiunta da Zacte.","Stato del progetto","Anteprima Web verificata","Build native riuscite; la nuova distribuzione attende la revisione delle licenze.","Dispositivi: uso su telefono e TV riportato dal responsabile; verifica indipendente dettagliata ancora aperta.","Registrazioni reali del prodotto","Che cosa significa zacte?"],"ar":["نهاية ما لا ينتهي.","لا حساب إلزامياً. لا إعلانات يضيفها Zacte.","حالة المشروع","معاينة الويب تم التحقق منها","نجحت عمليات البناء الأصلية؛ ينتظر التوزيع الجديد مراجعة التراخيص.","الأجهزة: أفاد صاحب المشروع بنجاح الاستخدام على الهاتف والتلفاز؛ لا يزال التحقق المستقل المفصل معلقاً.","تسجيلات حقيقية للمنتج","ما معنى zacte؟"],"ja":["終わりのないものに、終わりを。","アカウント登録は必須ではありません。Zacte による広告追加はありません。","プロジェクトの状況","Web プレビュー検証済み","ネイティブビルドは成功。新しい配布はライセンス審査待ちです。","実機：プロジェクト所有者はスマートフォンと TV での動作を報告。独立した詳細検証は未完了です。","実際の製品の録画","zacte とは？"],"ru":["Конец бесконечности.","Без обязательной учётной записи. Без рекламы, добавленной Zacte.","Состояние проекта","Веб-версия проверена","Нативные сборки успешны; новая публикация ожидает проверки лицензий.","Устройства: владелец проекта сообщил об успешной работе на телефоне и ТВ; независимая подробная проверка не завершена.","Реальные записи продукта","Что означает zacte?"],"zh":["让无尽有尽头。","无需强制注册。Zacte 不添加广告。","项目状态","Web 预览已验证","原生构建成功；新安装包发布等待许可证审核。","实机：项目负责人报告手机和电视运行成功；独立详细验收尚未完成。","真实产品录屏","zacte 是什么意思？"],"id":["Akhir dari yang tak berujung.","Tanpa akun wajib. Tanpa iklan tambahan dari Zacte.","Status proyek","Pratinjau Web terverifikasi","Build native berhasil; distribusi baru menunggu tinjauan lisensi.","Perangkat: pemilik melaporkan penggunaan ponsel dan TV berhasil; verifikasi independen terperinci masih tertunda.","Rekaman produk nyata","Apa arti zacte?"],"hi":["अंतहीन का अंत।","अनिवार्य खाता नहीं। Zacte कोई विज्ञापन नहीं जोड़ता।","परियोजना की स्थिति","वेब पूर्वावलोकन सत्यापित","नेटिव बिल्ड सफल; नए इंस्टॉलर का वितरण लाइसेंस समीक्षा की प्रतीक्षा में है।","डिवाइस: परियोजना स्वामी ने फ़ोन और टीवी पर सफल उपयोग बताया; स्वतंत्र विस्तृत सत्यापन बाकी है।","उत्पाद की वास्तविक रिकॉर्डिंग","zacte का क्या अर्थ है?"]}
SYNC_COPY = {"en":["Continue on another screen.","Share a saved film or series position with your associated screens. Offline screens receive queued positions when you reconnect them. No central account or media address is shared.","Playback synchronization guide","Three browser profiles validated; explicit invitations and physical-device acceptance remain separate."],"fr":["Reprenez sur un autre écran.","Partagez une position enregistrée de film ou de série avec vos écrans associés. Les écrans hors ligne reçoivent les positions en attente à leur reconnexion. Aucun compte central ni adresse média partagée.","Guide de synchronisation","Trois profils de navigateur validés ; invitations explicites et validation sur appareils physiques distinctes."],"de":["Auf einem anderen Bildschirm fortsetzen.","Teilen Sie eine gespeicherte Film- oder Serienposition mit Ihren verbundenen Geräten. Offline-Geräte erhalten ausstehende Positionen beim erneuten Verbinden. Kein zentrales Konto und keine übermittelte Medienadresse.","Anleitung zur Synchronisierung","Drei Browserprofile geprüft; explizite Einladungen und Tests auf physischen Geräten bleiben getrennt."],"es":["Continúa en otra pantalla.","Comparte una posición guardada de una película o serie con tus pantallas asociadas. Las pantallas sin conexión reciben las posiciones pendientes al reconectarse. Sin cuenta central ni envío de direcciones multimedia.","Guía de sincronización","Tres perfiles de navegador validados; invitaciones explícitas y pruebas físicas por separado."],"pt":["Continue em outra tela.","Compartilhe a posição salva de um filme ou série com suas telas associadas. Telas offline recebem posições pendentes ao reconectar. Sem conta central nem envio de endereço de mídia.","Guia de sincronização","Três perfis de navegador validados; convites explícitos e testes físicos separados."],"it":["Riprendi su un altro schermo.","Condividi la posizione salvata di un film o una serie con gli schermi associati. Gli schermi offline ricevono le posizioni in attesa alla riconnessione. Nessun account centrale o indirizzo multimediale condiviso.","Guida alla sincronizzazione","Tre profili browser verificati; inviti espliciti e verifica su dispositivi fisici separata."],"ar":["تابع على شاشة أخرى.","شارك موضع المشاهدة المحفوظ لفيلم أو مسلسل مع الشاشات المرتبطة. تتلقى الشاشات غير المتصلة المواضع المعلقة عند إعادة اتصالها. لا حساب مركزي ولا مشاركة لعنوان الوسائط.","دليل المزامنة","تم التحقق من ثلاثة ملفات تعريف للمتصفح؛ تبقى الدعوات الصريحة واختبارات الأجهزة الفعلية منفصلة."],"ja":["別の画面で続きを。","保存した映画やシリーズの再生位置を関連付けた画面と共有。オフラインの画面は再接続時に保留中の位置を受信します。中央アカウントやメディアアドレスの共有は不要です。","同期ガイド","3つのブラウザプロファイルで検証済み。明示的な招待と実機検証は別途必要です。"],"ru":["Продолжайте на другом экране.","Поделитесь сохранённой позицией фильма или сериала со связанными экранами. Отключённые экраны получают отложенные позиции при повторном подключении. Без центральной учётной записи и передачи адреса медиа.","Руководство по синхронизации","Проверены три профиля браузера; явные приглашения и проверка физических устройств отдельно."],"zh":["在另一块屏幕上继续。","将电影或剧集的已保存播放位置分享给已关联的屏幕。离线屏幕重新连接时会收到待发送的位置。无需中心账户，不共享媒体地址。","同步指南","已验证三个浏览器配置；显式邀请及实体设备验证仍单独进行。"],"id":["Lanjutkan di layar lain.","Bagikan posisi film atau serial yang tersimpan ke layar yang telah dipasangkan. Layar offline menerima posisi tertunda saat tersambung kembali. Tanpa akun pusat atau berbagi alamat media.","Panduan sinkronisasi","Tiga profil browser tervalidasi; undangan eksplisit dan pengujian perangkat fisik tetap terpisah."],"hi":["दूसरी स्क्रीन पर जारी रखें।","फ़िल्म या सीरीज़ की सहेजी गई स्थिति जुड़े हुए स्क्रीन के साथ साझा करें। ऑफ़लाइन स्क्रीन को फिर से जोड़ने पर लंबित स्थिति मिलती है। कोई केंद्रीय खाता या मीडिया पता साझा नहीं होता।","सिंक्रनाइज़ेशन गाइड","तीन ब्राउज़र प्रोफ़ाइल सत्यापित; स्पष्ट आमंत्रण और वास्तविक उपकरण परीक्षण अलग हैं।"]}
for locale,values in SYNC_COPY.items():
    COPY[locale].extend(values)
KEYS=['editorialHeadline','editorialPromise','projectStatus','verifiedWeb','nativeStatus','physicalStatus','realRecordings','verbLink','syncHeadline','syncDetail','syncGuide','syncStatus']

def apply(root):
    root=Path(root)
    page=root/'index.html'
    html=page.read_text(encoding='utf-8')
    # One real product surface instead of a concept picture plus a second media section.
    start=html.index('<section class="section choice-examples"')
    end=html.index('</section>',start)+len('</section>')
    examples=html[start:end]
    tabs=examples[examples.index('<div class="choice-tabs"'):examples.index('<div class="actions">')]
    tabs=tabs.replace('<div class="choice-tabs"', '<div class="choice-tabs"')
    html=html[:start]+html[end:]
    hero='<div class="hero-product"><section id="examples" class="hero-recordings" aria-label="Product recordings" data-copy-aria="realRecordings">'+tabs+'</section></div>'
    html,n=re.subn(r'<div class="hero-product"><svg class="opening-art hero-film".*?</svg></div>',lambda _:hero,html,count=1,flags=re.S);assert n==1
    html,n=re.subn(r'<p class="eyebrow" data-copy="meaning">.*?</p>\s*<h1>.*?</h1>','<h1 data-copy="editorialHeadline">The end of endless.</h1>',html,count=1,flags=re.S);assert n==1
    html=html.replace('<p class="intro" data-copy="heroMission">','<p class="intro" data-copy="heroMission">',1)
    html=html.replace('<div class="actions"><a class="button primary" href="demo.html"', '<p class="hero-promise" data-copy="editorialPromise">No mandatory account. No ads added by Zacte.</p><div class="actions"><a class="button primary" href="demo.html"',1)
    html=html.replace('<a class="culture-entry" href="zacte.html" data-copy="zactCta">GO ZACTE.</a>','<div class="landing-lexicon"><p class="zact-verb" data-copy="zactVerb">Zacte · verb · zap + act</p><p class="zact-definition" data-copy="zactDefinition">Take the stream you choose, without having to put up with everything around it.</p><a class="culture-entry" href="zacte.html" data-copy="verbLink">What does zacte mean?</a></div><a class="status-link" href="status.html" data-copy="projectStatus">Project status</a>',1)
    # Slogans now have distinct purposes: one product headline and a cultural link.
    html=html.replace('<a href="zacte.html" data-copy="zactCta">GO ZACTE.</a>','<a href="zacte.html" data-copy="verbLink">What does zacte mean?</a>')
    html=html.replace('<h2 data-copy="manifestoHeadline">THE END OF ENDLESS SCROLLING.</h2>','<h2 data-copy="cultureKicker">A culture of choice</h2>',1)
    html,n=re.subn(r'<p class="signature-line" lang="en">.*?</p>','',html,count=1,flags=re.S);assert n==1
    # The four product cards, three-step connection and attention scene remain;
    # remove the repeated commitment block and move proof gallery out of marketing.
    html,n=re.subn(r'<section class="section control-section">.*?</section>','',html,count=1,flags=re.S);assert n==1
    evidence=re.search(r'<details class="runtime-evidence">.*?</details>',html,re.S)
    assert evidence
    gallery=evidence.group(0)
    html=html.replace(gallery,'',1)
    html,n=re.subn(r'<p class="fine"><a href="https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/DEVICE-VALIDATION.md"[^>]*>.*?</a></p>','',html,count=1,flags=re.S);assert n==1
    html,n=re.subn(r'<div class="actions"><a class="button primary" href="player.html\?showcase=1" data-copy="exploreFull">.*?</div>','<div class="actions"><a class="button outline" href="docs/#pair" data-copy="readGuide">Explore the connection guide</a></div>',html,count=1,flags=re.S);assert n==1
    html=html.replace('<a class="button outline" href="player.html" data-copy="open">Open Web Player</a></div></section><section id="download"', '</div></section><section id="download"',1)
    html=html.replace('<div class="footlinks">','<div class="footlinks"><a href="status.html" data-copy="projectStatus">Project status</a>',1)
    # Put the new capability inside the existing Connect card, not a repeated marketing section.
    old='<p class="availability" data-copy="connectPlatforms">Local network · native preview · experimental Web pairing</p>'
    assert old in html
    html=html.replace(old,old+'<div class="connect-continuity"><h4 data-copy="syncHeadline">Continue on another screen.</h4><p data-copy="syncDetail">Share a saved film or series position with your associated screens. Offline screens receive queued positions when you reconnect them. No central account or media address is shared.</p><a href="https://github.com/sdev-ch/zacte/blob/f9f3c5a94b6a22f7170c968a73e4c596cf33e07d/docs/CONNECT-PLAYBACK-GUIDE.md" data-copy="syncGuide">Playback synchronization guide</a></div>',1)
    # Keep the download-version qualification; it is material to the user.
    page.write_text(html,encoding='utf-8')
    # Separate status page, same local navigation/theme/language shell. No fake device claims.
    prefix=html[:html.index('<main id="main">')].replace('data-front-page="landing"','data-front-page="status"').replace('<title>Zacte — Your media. Your choices.</title>','<title>Zacte — Project status</title>')
    suffix=html[html.index('</main><footer')+len('</main>'):].replace('<script src="landing-motion.js"></script>','')
    gallery=gallery.replace('<details class="runtime-evidence">','<details class="runtime-evidence" open>',1)
    status='''<main id="main"><section class="section project-status"><div class="section-title"><p class="eyebrow">0.1.5 · 2027-01-02</p><h1 data-copy="projectStatus">Project status</h1><p data-copy="preview">0.1.5 · Development preview</p></div><div class="status-grid"><article><h2 data-copy="verifiedWeb">Verified Web preview</h2><p><a href="https://github.com/sdev-ch/zacte/actions/runs/53294987433">Web validation · 53294987433</a> · <a href="https://github.com/sdev-ch/zacte/actions/workflows/deploy-015-site.yml">Deployment workflow</a></p></article><article><h2>Android · TV · Windows</h2><p data-copy="nativeStatus">Native builds passed; new installer distribution awaits license review.</p><p><a href="https://github.com/sdev-ch/zacte/actions/runs/53294987454">Build evidence · 12 technical jobs</a> · <a href="https://github.com/sdev-ch/zacte/actions/runs/53294987454/job/165047646447">Distribution gate</a></p></article><article><h2 data-copy="heroProof">Real software. Open source.</h2><p data-copy="physicalStatus">Physical devices: successful phone and TV use reported by the project owner; detailed independent acceptance remains open.</p><p><a href="https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/DEVICE-VALIDATION.md">Device validation</a> · <a href="https://github.com/sdev-ch/zacte/blob/main/docs/DEVELOPMENT-STATUS.md">Full development record</a></p></article><article><h2>Zacte Connect</h2><p data-copy="syncStatus">Three browser profiles validated; explicit invitations and physical-device acceptance remain separate.</p><p><a href="https://github.com/sdev-ch/zacte/blob/f9f3c5a94b6a22f7170c968a73e4c596cf33e07d/docs/CONNECT-PLAYBACK-GUIDE.md" data-copy="syncGuide">Playback synchronization guide</a></p></article></div>'''+gallery+'''<p class="fine"><a href="https://github.com/sdev-ch/zacte/actions">GitHub Actions</a> · <a href="https://github.com/sdev-ch/zacte/commit/f9f3c5a94b6a22f7170c968a73e4c596cf33e07d">Runtime f9f3c5a</a> · <a href="https://github.com/sdev-ch/zacte/actions/runs/53209118366">Legacy test failure</a></p><a class="button outline" href="./" data-copy="close">Close</a></section></main>'''
    (root/'status.html').write_text(prefix+status+suffix,encoding='utf-8')
    front=root/'front.js';js=front.read_text(encoding='utf-8')
    # The product recordings are now a single explicit choice at every width.
    js=js.replace("choiceTabs.hidden=!choiceNarrow.matches;","choiceTabs.hidden=false;").replace("article.hidden=choiceNarrow.matches&&!active;","article.hidden=!active;")
    # Remove only the superseded hero concept animation, retain the scroll film.
    a=js.index(' const heroSection=document.querySelector');b=js.index(' function readScroll()',a)
    js=js[:a]+js[b:]
    js=js.replace('scheduled=false;paintHero();const line=readingLine();','scheduled=false;const line=readingLine();',1)
    a=js.index(' function enterHero()');b=js.index('\n for(const b of picks)',a)
    js=js[:a]+js[b:]
    needle="const language=document.getElementById('language')"
    assert js.count(needle)==1
    inject='for(const [locale,values] of Object.entries('+json.dumps(COPY,ensure_ascii=False)+'))translations[locale]={...translations[locale],...Object.fromEntries('+json.dumps(KEYS)+'.map((k,i)=>[k,values[i]]))};\n'
    js=js.replace(needle,inject+needle,1)
    js=js.replace("culturePage=document.body.dataset.frontPage==='culture',supported=landing||culturePage?", "culturePage=document.body.dataset.frontPage==='culture',statusPage=document.body.dataset.frontPage==='status',supported=landing||culturePage||statusPage?")
    js=js.replace("const localeKey=landing||culturePage?", "const localeKey=landing||culturePage||statusPage?")
    front.write_text(js,encoding='utf-8')
    css=root/'front.css'
    css.write_text(css.read_text(encoding='utf-8')+'''
/* Product-first editorial layout; existing local attention/download motion retained. */
.editorial-hero{grid-template-columns:minmax(0, .9fr) minmax(0, 1.1fr);align-items:center;gap:clamp(18px,4vw,48px);padding-block:clamp(24px,4vw,50px)}
.editorial-hero .hero-copy{display:block;min-width:0}
.editorial-hero .hero-product{grid-row:auto;grid-column:auto;width:100%;max-width:680px;min-width:0;align-self:center;margin:0;justify-self:center}
.editorial-hero h1{font-size:clamp(38px,5vw,65px);line-height:1.04;text-wrap:balance;margin:8px 0 14px}
.hero-promise{font-size:13px;font-weight:600;margin:12px 0;color:var(--text)}
.landing-lexicon{margin:16px 0 6px;border-inline-start:2px solid var(--line);padding-inline-start:12px}
.landing-lexicon .zact-verb{font-size:13px;font-weight:650;margin:0 0 5px}
.landing-lexicon .zact-definition{font-size:14px;line-height:1.5;color:var(--muted);margin:0}
.landing-lexicon .culture-entry,.status-link{font-size:13px;text-decoration:underline;text-underline-offset:3px;display:inline-block;min-height:44px;align-content:center}
.hero-recordings .choice-tabs:not([hidden]){display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:5px;margin:0 0 10px}
.hero-recordings .choice-tabs button{border:1px solid var(--line);background:transparent;color:var(--text);border-radius:8px;min-width:0;min-height:44px;padding:7px 4px;font-size:13px;overflow-wrap:anywhere}
.hero-recordings .choice-tabs button[aria-pressed=true]{background:var(--button);color:var(--on)}
.hero-recordings .choice-tabs button span:first-child{display:none}
.hero-recordings .choice-films{display:grid;grid-template-columns:minmax(0,1fr);margin:0;gap:0}
.hero-recordings .choice-film h3{font-size:14px;min-height:0;margin:0}
.hero-recordings .choice-film h3>span:first-child{display:none}
.hero-recordings .choice-film video{aspect-ratio:16/9;height:auto;max-height:60svh;object-fit:contain;border-radius:12px}
.hero-recordings .fine{font-size:12px;line-height:1.45;margin:8px 0}
.story-section{padding-block:clamp(28px,4vw,56px)}
.story-step{min-height:clamp(220px,40vh,400px);padding-block:20px}
.connect-continuity{border-top:1px solid var(--line);padding-top:12px;margin-top:12px;min-width:0}.connect-continuity h4{font-size:15px;margin:0 0 6px}.connect-continuity a{font-size:13px;text-decoration:underline;text-underline-offset:3px;overflow-wrap:anywhere}
.project-status{max-width:960px}
.project-status h1{font-size:clamp(36px,5vw,60px);line-height:1.08}
.status-grid{display:grid;grid-template-columns:minmax(0,1fr);gap:12px;margin:24px 0}
.status-grid article{border-top:1px solid var(--line);padding:16px 0;min-width:0}
.status-grid h2{font-size:19px;margin-bottom:8px}
.project-status a{overflow-wrap:anywhere;text-decoration:underline;text-underline-offset:3px}
.project-status .runtime-evidence{margin-block:20px}
@media(max-width:900px){
 .editorial-hero{grid-template-columns:minmax(0,1fr);gap:20px}
 .editorial-hero .hero-product{grid-row:auto;max-width:680px}
 .editorial-hero .hero-copy{display:block}
 .editorial-hero h1{font-size:clamp(34px,8vw,54px)}
 .story-step{min-height:clamp(220px,39dvh,360px)}
}
''',encoding='utf-8')
