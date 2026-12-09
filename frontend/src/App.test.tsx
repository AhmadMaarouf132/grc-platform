import { fireEvent, render, screen } from '@testing-library/react';
import App from './App';
import './i18n';

test('starts in Arabic RTL and switches to English LTR', () => {
  render(<App />);
  expect(screen.getByText('سجل المخاطر')).toBeTruthy();

  fireEvent.click(screen.getByText('English'));
  expect(screen.getByText('Risk register')).toBeTruthy();
  expect(document.documentElement.dir).toBe('ltr');
});
