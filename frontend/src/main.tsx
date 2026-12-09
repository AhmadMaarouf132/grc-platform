import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import i18n, { directionOf } from './i18n';

document.documentElement.lang = i18n.language;
document.documentElement.dir = directionOf(i18n.language);

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
