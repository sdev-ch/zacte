/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
window.ZI18n = (() => {
    const supported = ['en','fr','de','es','pt','it','ar','zh','hi','ja','ru'];
    let lang = 'en';
    try { const saved=localStorage.getItem('zapnoria-language'); lang=supported.includes(saved)?saved:'en'; } catch {}
    const demoWallCopy={"fr":"Quatre écrans dans le Player complet.","de":"Vier Ansichten im vollständigen Player.","es":"Cuatro vistas en el Player completo.","pt":"Quatro vistas no Player completo.","it":"Quattro viste nel Player completo.","ar":"أربع شاشات في المشغّل الكامل.","zh":"完整播放器支持四画面。","hi":"पूर्ण प्लेयर में चार दृश्य उपलब्ध हैं।","ja":"フル版プレーヤーでは4画面に対応。","ru":"Четыре экрана в полной версии Player."};
    const t = key => {
        if(key==='Four views available in the full Player.')return demoWallCopy[lang]??key;
        if(key==='Four views are not available in the demo. Use the full Zacte Player.')return ({"fr":"Le mode quatre écrans n’est pas disponible dans la démo. Utilisez le Player Zacte complet.","de":"Vier Ansichten sind in der Demo nicht verfügbar. Verwenden Sie den vollständigen Zacte Player.","es":"Las cuatro vistas no están disponibles en la demo. Usa el Zacte Player completo.","pt":"Quatro ecrãs não estão disponíveis na demonstração. Use o Zacte Player completo.","it":"Le quattro viste non sono disponibili nella demo. Usa Zacte Player completo.","ar":"وضع الشاشات الأربع غير متاح في النسخة التجريبية. استخدم مشغّل Zacte الكامل.","zh":"演示版不支持四画面。请使用完整版 Zacte Player。","hi":"डेमो में चार दृश्य उपलब्ध नहीं हैं। पूरा Zacte Player इस्तेमाल करें।","ja":"デモ版では4画面表示を利用できません。完全版の Zacte Player をご利用ください。","ru":"Режим четырёх экранов недоступен в демоверсии. Используйте полную версию Zacte Player."})[lang]??key;
        const value=lang==='fr'?(window.ZFrench[key]??(key==='Light'?'Clair':key)):(window.ZGlobal?.[lang]?.[key]??key);
        return typeof value==='string'?value.replaceAll('Zapnoria','Zacte').replaceAll('ZAPNORIA','ZACTE').replaceAll('ZAP<span>NORIA</span>','ZAC<span>TE</span>').replaceAll('sdev-ch.github.io/zapnoria','sdev-ch.github.io/zacte'):value;
    };
    function setLanguage(value) {
        lang = supported.includes(value) ? value : 'en';
        try { localStorage.setItem('zapnoria-language', lang); } catch {}
    }
    function applyStatic() {
        document.documentElement.lang = lang; document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
        for (const el of document.querySelectorAll('[data-i18n]')) el.textContent = t(el.dataset.i18n);
        for (const el of document.querySelectorAll('[data-i18n-aria]')) el.setAttribute('aria-label', t(el.dataset.i18nAria));
    }
    return { t, setLanguage, language: () => lang, applyStatic };
})();
