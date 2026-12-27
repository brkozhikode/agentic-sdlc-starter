import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, it, vi } from 'vitest';
import { CreatePaymentForm } from './CreatePaymentForm';

async function fillAndSubmit() {
  const user = userEvent.setup();
  render(<CreatePaymentForm />);
  await user.type(screen.getByLabelText('From account'), ' DEBTOR01 ');
  await user.type(screen.getByLabelText('To account'), 'CREDITOR01');
  await user.type(screen.getByLabelText('Amount'), '10.50');
  await user.selectOptions(screen.getByLabelText('Currency'), 'EUR');
  await user.click(screen.getByRole('button', { name: 'Create payment' }));
}

it('sends the payment and confirms it', async () => {
  const fetchMock = vi
    .fn<typeof fetch>()
    .mockResolvedValue(Response.json({ id: '1', amount: '10.50', currency: 'EUR' }));
  vi.stubGlobal('fetch', fetchMock);

  await fillAndSubmit();

  expect(await screen.findByRole('status')).toHaveTextContent('Payment of 10.50 EUR received.');
  expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  expect(fetchMock.mock.calls[0]?.[0]).toBe('/api/v1/payments');
  expect(fetchMock.mock.calls[0]?.[1]).toMatchObject({
    method: 'POST',
    body: JSON.stringify({
      debtorAccount: 'DEBTOR01',
      creditorAccount: 'CREDITOR01',
      amount: '10.50',
      currency: 'EUR',
    }),
  });
});

it('blocks a second submit while the first is in flight', async () => {
  vi.stubGlobal(
    'fetch',
    vi.fn(() => new Promise(() => undefined)),
  );

  await fillAndSubmit();

  expect(screen.getByRole('button')).toBeDisabled();
});

it('shows the reason when the backend rejects the payment', async () => {
  vi.stubGlobal(
    'fetch',
    vi.fn().mockResolvedValue(Response.json({ detail: 'Amount is too large' }, { status: 422 })),
  );

  await fillAndSubmit();

  expect(await screen.findByRole('alert')).toHaveTextContent('Amount is too large');
  expect(screen.getByRole('button')).toBeEnabled();
});

it('explains a network failure', async () => {
  vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));

  await fillAndSubmit();

  expect(await screen.findByRole('alert')).toHaveTextContent('cannot be reached');
});
