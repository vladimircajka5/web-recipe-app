import { HttpClient, httpResource, type HttpResourceRef } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../env/environment';
import type { RecipeDetailDto } from '../recipes/recipe.model';
import type { UpdateUserProfileData, UserProfileData } from './user.model';

@Injectable({ providedIn: 'root' })
export class UserService {

  private readonly http = inject(HttpClient);

  loadProfile(id: Signal<string>): HttpResourceRef<UserProfileData | undefined> {
    return httpResource<UserProfileData>(() => `${environment.apiHost}/api/users/${id()}`);
  }

  loadPublishedRecipes(id: Signal<string>): HttpResourceRef<RecipeDetailDto[] | undefined> {
    return httpResource<RecipeDetailDto[]>(() => `${environment.apiHost}/api/users/${id()}/recipes`);
  }

  updateProfile(id: string, data: UpdateUserProfileData, profilePicture: File | null): Observable<UserProfileData> {
    const formData = new FormData();
    formData.append('profile', new Blob([JSON.stringify(data)], { type: 'application/json' }));

    if (profilePicture !== null) {
      formData.append('profilePicture', profilePicture);
    }

    return this.http.put<UserProfileData>(`${environment.apiHost}/api/users/${id}`, formData);
  }
}