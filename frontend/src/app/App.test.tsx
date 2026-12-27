import { render, screen } from '@testing-library/react';
import { expect, it } from 'vitest';
import { App } from './App';

it('shows the payment form', () => {
  render(<App />);

  expect(screen.getByRole('heading', { name: 'Payments' })).toBeVisible();
  expect(screen.getByRole('button', { name: 'Create payment' })).toBeEnabled();
});
