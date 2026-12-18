import type { HttpErrorResponse } from '@angular/common/http';

// Reads a server error message only when the response has the expected shape.
export function getHttpErrorMessage(error: HttpErrorResponse, fallback: string): string {
  const body: unknown = error.error;

  if (typeof body === 'object' && body !== null && 'message' in body) {
    const message: unknown = body.message;

    if (typeof message === 'string' && message.length > 0) {
      return message;
    }
  }

  return fallback;
}
