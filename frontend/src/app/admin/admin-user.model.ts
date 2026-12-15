export interface AdminUserData {
  id: number;
  username: string;
  email: string;
  roles: string[];
}

export interface AdminUserQuery {
  search: string;
  page: number;
}