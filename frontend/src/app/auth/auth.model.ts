// Data contracts for authentication and account management.
export interface RegisterUserData {
  username: string;
  email: string;
  password: string;
  confirmPassword: string;
}

export interface LoginData {
  username: string;
  password: string;
}

export interface UserTokenState {
  accessToken: string;
  expiresIn: number;
  refreshToken: string;
}

export interface CurrentUserData {
  id: number;
  username: string;
  email: string;
  roles: string[];
  profilePictureUrl: string | null;
}

export interface ChangePasswordData {
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
}

export interface ForgotPasswordData {
  email: string;
}

export interface ResetPasswordData {
  newPassword: string;
  confirmPassword: string;
}
