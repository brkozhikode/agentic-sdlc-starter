import { useRef, useState } from 'react';
import { ApiError } from '../../shared/api/client';
import { createPayment, type Payment } from './paymentsApi';

type Outcome =
  | { kind: 'idle' }
  | { kind: 'sending' }
  | { kind: 'created'; payment: Payment }
  | { kind: 'failed'; message: string };

function field(data: FormData, name: string): string {
  const value = data.get(name);
  return typeof value === 'string' ? value.trim() : '';
}

/** Not crypto.randomUUID, which browsers offer only over HTTPS and on localhost. */
function newKey(): string {
  const bytes = crypto.getRandomValues(new Uint8Array(16));
  return Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('');
}

export function CreatePaymentForm() {
  const [outcome, setOutcome] = useState<Outcome>({ kind: 'idle' });
  // The key of each payment that is not confirmed. A failed request may still have been stored, so
  // a retry must reuse its key. Different details are a different payment and get their own key.
  const unconfirmedKeys = useRef(new Map<string, string>());

  async function submit(data: FormData) {
    setOutcome({ kind: 'sending' });
    const details = {
      debtorAccount: field(data, 'debtorAccount'),
      creditorAccount: field(data, 'creditorAccount'),
      amount: field(data, 'amount'),
      currency: field(data, 'currency'),
    };
    const fingerprint = JSON.stringify(details);
    const key = unconfirmedKeys.current.get(fingerprint) ?? newKey();
    unconfirmedKeys.current.set(fingerprint, key);
    try {
      const payment = await createPayment(details, key);
      unconfirmedKeys.current.delete(fingerprint);
      setOutcome({ kind: 'created', payment });
    } catch (error) {
      const message =
        error instanceof ApiError ? error.message : 'The payment service cannot be reached.';
      setOutcome({ kind: 'failed', message });
    }
  }

  return (
    <form
      onSubmit={(event) => {
        event.preventDefault();
        void submit(new FormData(event.currentTarget));
      }}
    >
      <label htmlFor="debtorAccount">From account</label>
      <input id="debtorAccount" name="debtorAccount" required />

      <label htmlFor="creditorAccount">To account</label>
      <input id="creditorAccount" name="creditorAccount" required />

      <label htmlFor="amount">Amount</label>
      <input id="amount" name="amount" inputMode="decimal" required />

      <label htmlFor="currency">Currency</label>
      <select id="currency" name="currency">
        <option>GBP</option>
        <option>EUR</option>
        <option>USD</option>
      </select>

      <button type="submit" disabled={outcome.kind === 'sending'}>
        Create payment
      </button>

      {outcome.kind === 'created' && (
        <p role="status">
          Payment of {outcome.payment.amount} {outcome.payment.currency} received.
        </p>
      )}
      {outcome.kind === 'failed' && <p role="alert">{outcome.message}</p>}
    </form>
  );
}
