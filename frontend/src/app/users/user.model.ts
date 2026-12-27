// Data contracts for public profiles and profile updates.
export interface UserProfileData {
  id: number;
  username: string;
  profilePictureUrl: string | null;
  region: string | null;
  biography: string | null;
  publishedRecipeCount: number;
}

export interface UpdateUserProfileData {
  removeProfilePicture: boolean;
  region: string;
  biography: string | null;
}