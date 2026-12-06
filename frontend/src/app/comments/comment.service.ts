import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { CommentDto, CreateCommentData } from './comment.model';

@Injectable({ providedIn: 'root' })
export class CommentService {
  private readonly http = inject(HttpClient);

  loadComments(recipeId: Signal<number>) {
    return httpResource<CommentDto[]>(
      () => `${environment.apiHost}/api/recipes/${recipeId()}/comments`,
    );
  }

  createComment(recipeId: number, data: CreateCommentData): Observable<CommentDto> {
    return this.http.post<CommentDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/comments`,
      data,
    );
  }
}