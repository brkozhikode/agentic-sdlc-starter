import { useState } from 'react';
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

export function CreatePaymentForm() {
  const [outcome, setOutcome] = useState<Outcome>({ kind: 'idle' });

  async function submit(data: FormData) {
    setOutcome({ kind: 'sending' });
    try {
      const payment = await createPayment({
        debtorAccount: field(data, 'debtorAccount'),
        creditorAccount: field(data, 'creditorAccount'),
        amount: field(data, 'amount'),
        currency: field(data, 'currency'),
      });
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
