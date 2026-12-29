/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
window.ZI18n = (() => {
    const supported = ['en','fr','de','es','pt','it','ar','zh','hi','ja','ru'];
    let lang = 'en';
    try { const saved=localStorage.getItem('zapnoria-language'); lang=supported.includes(saved)?saved:'en'; } catch {}
    const t = key => {
        const value=lang==='fr'?(window.ZFrench[key]??(key==='Light'?'Clair':key)):(window.ZGlobal?.[lang]?.[key]??key);
        return typeof value==='string'?value.replaceAll('sdev-ch.github.io/zapnoria','sdev-ch.github.io/zacte').replaceAll('github.com/sdev-ch/zapnoria','github.com/sdev-ch/zacte').replace(/zapnor(?:ia|ea)/gi,m=>m===m.toUpperCase()?'ZACTE':'Zacte').replaceAll('ZAP<span>NORIA</span>','ZAC<span>TE</span>'):value;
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
