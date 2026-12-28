/** The message is written for the user. The backend sends it as an RFC 9457 problem document. */
export class ApiError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

const FALLBACK = 'Something went wrong. Please try again.';

export async function request(
  path: string,
  init: { method: string; body?: unknown; headers?: Record<string, string> },
) {
  const response = await fetch(path, {
    method: init.method,
    headers: { ...init.headers, 'Content-Type': 'application/json', Accept: 'application/json' },
    ...(init.body === undefined ? {} : { body: JSON.stringify(init.body) }),
  });
  if (!response.ok) {
    throw new ApiError(response.status, await problemDetail(response));
  }
  return (await response.json()) as unknown;
}

async function problemDetail(response: Response): Promise<string> {
  try {
    const problem = (await response.json()) as { detail?: unknown } | null;
    return typeof problem?.detail === 'string' ? problem.detail : FALLBACK;
  } catch {
    return FALLBACK;
  }
}
