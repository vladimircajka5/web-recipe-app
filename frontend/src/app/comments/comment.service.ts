import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { 
  CommentDto,
  CreateCommentData,
  CommentSortDirection,
  UpdateCommentData 
} from './comment.model';

@Injectable({ providedIn: 'root' })
export class CommentService {
  private readonly http = inject(HttpClient);

  loadComments(recipeId: Signal<number>, sortDirection: Signal<CommentSortDirection>) {
    return httpResource<CommentDto[]>(() => ({
      url: `${environment.apiHost}/api/recipes/${recipeId()}/comments`,
      params: { direction: sortDirection() },
    }));
  }

  createComment(
    recipeId: number,
    data: CreateCommentData,
    photos: readonly File[] = [],
  ): Observable<CommentDto> {
    return this.http.post<CommentDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/comments`,
      this.buildCreateBody(data, photos),
    );
  }

  createReply(
    recipeId: number,
    commentId: number,
    data: CreateCommentData,
    photos: readonly File[] = [],
  ): Observable<CommentDto> {
    return this.http.post<CommentDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/comments/${commentId}/replies`,
      this.buildCreateBody(data, photos),
    );
  }

  private buildCreateBody(data: CreateCommentData, photos: readonly File[]): CreateCommentData | FormData {
    if (photos.length === 0) {
      return data;
    }

    const body = new FormData();
    body.append('comment', new Blob([JSON.stringify(data)], { type: 'application/json' }));

    for (const photo of photos) {
      body.append('photos', photo);
    }

    return body;
  }

  updateComment(
    recipeId: number,
    commentId: number,
    data: UpdateCommentData,
  ): Observable<CommentDto> {
    return this.http.put<CommentDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/comments/${commentId}`,
      data,
    );
  }

  deleteComment(recipeId: number, commentId: number): Observable<void> {
    return this.http.delete<void>(
      `${environment.apiHost}/api/recipes/${recipeId}/comments/${commentId}`,
    );
  }
}

  