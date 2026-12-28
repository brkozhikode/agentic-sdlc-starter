import { request } from '../../shared/api/client';

/** Amounts are strings end to end. Never convert money to a JavaScript number. */
export interface NewPayment {
  debtorAccount: string;
  creditorAccount: string;
  amount: string;
  currency: string;
}

export interface Payment extends NewPayment {
  id: string;
  status: string;
  createdAt: string;
}

/** Send the same key again to retry a payment. The backend then stores it only once. */
export async function createPayment(payment: NewPayment, idempotencyKey: string): Promise<Payment> {
  return (await request('/api/v1/payments', {
    method: 'POST',
    headers: { 'Idempotency-Key': idempotencyKey },
    body: payment,
  })) as Payment;
}
