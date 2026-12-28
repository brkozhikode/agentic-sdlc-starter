import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { expect, it, vi, type Mock } from 'vitest';
import { CreatePaymentForm } from './CreatePaymentForm';

async function fillAndSubmit() {
  const user = userEvent.setup();
  render(<CreatePaymentForm />);
  await user.type(screen.getByLabelText('From account'), ' DEBTOR01 ');
  await user.type(screen.getByLabelText('To account'), 'CREDITOR01');
  await user.type(screen.getByLabelText('Amount'), '10.50');
  await user.selectOptions(screen.getByLabelText('Currency'), 'EUR');
  await user.click(screen.getByRole('button', { name: 'Create payment' }));
  return user;
}

function sentKeys(fetchMock: Mock<typeof fetch>) {
  return fetchMock.mock.calls.map(([, init]) => new Headers(init?.headers).get('Idempotency-Key'));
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

it.each([
  ['a network failure', () => Promise.reject(new TypeError('Failed to fetch'))],
  ['a gateway timeout', () => Promise.resolve(new Response('', { status: 504 }))],
])('reuses the key when the user retries after %s', async (_case, fail) => {
  const fetchMock = vi
    .fn<typeof fetch>()
    .mockImplementationOnce(fail)
    .mockResolvedValue(Response.json({ id: '1', amount: '10.50', currency: 'EUR' }));
  vi.stubGlobal('fetch', fetchMock);

  const user = await fillAndSubmit();
  await screen.findByRole('alert');
  await user.click(screen.getByRole('button'));
  await screen.findByRole('status');

  const [first, second] = sentKeys(fetchMock);
  expect(first).toMatch(/^[0-9a-f]{32}$/);
  expect(second).toBe(first);
});

it('uses a new key for changed details, and the first key when they are changed back', async () => {
  const fetchMock = vi.fn<typeof fetch>().mockRejectedValue(new TypeError('Failed to fetch'));
  vi.stubGlobal('fetch', fetchMock);

  const user = await fillAndSubmit();
  await screen.findByRole('alert');
  await user.selectOptions(screen.getByLabelText('Currency'), 'GBP');
  await user.click(screen.getByRole('button'));
  await screen.findByRole('alert');
  await user.selectOptions(screen.getByLabelText('Currency'), 'EUR');
  await user.click(screen.getByRole('button'));
  await screen.findByRole('alert');

  const [first, changed, changedBack] = sentKeys(fetchMock);
  expect(changed).not.toBe(first);
  expect(changedBack).toBe(first);
});

it('uses a new key for the same payment after the first one is confirmed', async () => {
  const fetchMock = vi
    .fn<typeof fetch>()
    .mockImplementation(() =>
      Promise.resolve(Response.json({ id: '1', amount: '10.50', currency: 'EUR' })),
    );
  vi.stubGlobal('fetch', fetchMock);

  const user = await fillAndSubmit();
  await screen.findByRole('status');
  await user.click(screen.getByRole('button'));
  await screen.findByRole('status');

  const [first, second] = sentKeys(fetchMock);
  expect(second).not.toBe(first);
});
