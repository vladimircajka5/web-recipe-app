import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../env/environment';
import type { RecipeDetailDto } from '../recipes/recipe.model';
import type { UpdateUserProfileData, UserProfileData } from './user.model';

@Injectable({ providedIn: 'root' })
export class UserService {

  private readonly http = inject(HttpClient);

  loadProfile(id: Signal<string>) {
    return httpResource<UserProfileData>(
      () => `${environment.apiHost}/api/users/${id()}`
    );
  }

  loadPublishedRecipes(id: Signal<string>) {
    return httpResource<RecipeDetailDto[]>(
      () => `${environment.apiHost}/api/users/${id()}/recipes`
    );
  }

  updateProfile(id: string, data: UpdateUserProfileData): Observable<UserProfileData> {
    return this.http.put<UserProfileData>(
      `${environment.apiHost}/api/users/${id}`,
      data
    );
  }
}
