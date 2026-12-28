import { expect, it, vi } from 'vitest';
import { ApiError, request } from './client';

function respondWith(response: Response) {
  const fetchMock = vi.fn<typeof fetch>().mockResolvedValue(response);
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
}

it('sends JSON and returns the parsed body', async () => {
  const fetchMock = respondWith(Response.json({ id: '1' }));

  await expect(request('/api/x', { method: 'POST', body: { a: 1 } })).resolves.toEqual({ id: '1' });

  expect(fetchMock).toHaveBeenCalledWith('/api/x', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: '{"a":1}',
  });
});

it('adds the headers of the caller', async () => {
  const fetchMock = respondWith(Response.json({}));

  await request('/api/x', { method: 'POST', headers: { 'X-Test': '1' } });

  expect(fetchMock.mock.calls[0]?.[1]?.headers).toEqual({
    'X-Test': '1',
    'Content-Type': 'application/json',
    Accept: 'application/json',
  });
});

it('leaves the body out when there is none', async () => {
  const fetchMock = respondWith(Response.json({}));

  await request('/api/x', { method: 'GET' });

  expect(fetchMock.mock.calls[0]?.[1]).not.toHaveProperty('body');
});

it.each([
  ['the problem detail', Response.json({ detail: 'Too large' }, { status: 422 }), 'Too large'],
  ['a fallback without a detail', Response.json({}, { status: 422 }), /try again/],
  ['a fallback for an empty problem', Response.json(null, { status: 422 }), /try again/],
  ['a fallback for a non-JSON body', new Response('<html>', { status: 422 }), /try again/],
])('fails with %s', async (_case, response, message) => {
  respondWith(response);

  const error: unknown = await request('/api/x', { method: 'GET' }).catch((e: unknown) => e);

  expect(error).toBeInstanceOf(ApiError);
  expect(error).toMatchObject({ name: 'ApiError', status: 422 });
  expect((error as ApiError).message).toMatch(message);
});
