// Shared password rules used by registration, password changes and resets.
export const MIN_PASSWORD_LENGTH = 7;
export const MAX_PASSWORD_LENGTH = 72;

interface PasswordValidationError {
  kind: 'blank' | 'passwordLength' | 'passwordMismatch';
  message: string;
}

export function validatePassword(value: string): PasswordValidationError | null {
  if (value.length > 0 && value.trim().length === 0) {
    return {
      kind: 'blank',
      message: 'Password cannot be blank.',
    };
  }

  if (new TextEncoder().encode(value).length > MAX_PASSWORD_LENGTH) {
    return {
      kind: 'passwordLength',
      message: 'Password cannot exceed 72 bytes.',
    };
  }

  return null;
}

export function validatePasswordConfirmation(value: string, password: string): PasswordValidationError | null {
  if (value.length > 0 && value !== password) {
    return {
      kind: 'passwordMismatch',
      message: 'Passwords do not match.',
    };
  }

  return null;
}