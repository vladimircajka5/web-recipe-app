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
}

export interface CurrentUserData {
  id: number;
  username: string;
  email: string;
  roles: string[];
}

export interface CurrentUserData {
  id: number;
  username: string;
  email: string;
  roles: string[];
  profilePictureUrl: string | null;
}