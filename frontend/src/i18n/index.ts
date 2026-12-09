import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import ar from './ar.json';
import en from './en.json';

export type Lang = 'ar' | 'en';

export const directionOf = (lang: string): 'rtl' | 'ltr' => (lang === 'ar' ? 'rtl' : 'ltr');

const stored = (typeof localStorage !== 'undefined' && localStorage.getItem('lang')) || 'ar';

i18n.use(initReactI18next).init({
  resources: { ar: { translation: ar }, en: { translation: en } },
  lng: stored,
  fallbackLng: 'ar',
  interpolation: { escapeValue: false },
});

/** Switches language and page direction together, keeping the current screen and its state. */
export function setLanguage(lang: Lang) {
  i18n.changeLanguage(lang);
  document.documentElement.lang = lang;
  document.documentElement.dir = directionOf(lang);
  localStorage.setItem('lang', lang);
}

export default i18n;
