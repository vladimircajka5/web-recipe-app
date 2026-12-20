import type { HttpErrorResponse } from '@angular/common/http';

// Reads a server error message only when the response has the expected shape.
export function getHttpErrorMessage(error: HttpErrorResponse, fallback: string): string {
  const body: unknown = error.error;

  if (typeof body !== 'object' || body === null) {
    return fallback;
  }

  if ('message' in body && typeof body.message === 'string' && body.message.length > 0) {
    return body.message;
  }

  if ('detail' in body && typeof body.detail === 'string' && body.detail.length > 0) {
    return body.detail;
  }
  
  return fallback;
}
