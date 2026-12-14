import { HttpClient, httpResource } from '@angular/common/http';
import { Injectable, inject, type Signal } from '@angular/core';
import type { Observable } from 'rxjs';

import { environment } from '../../env/environment';
import type { CommentDto, CreateCommentData, CommentSortDirection } from './comment.model';

@Injectable({ providedIn: 'root' })
export class CommentService {
  private readonly http = inject(HttpClient);

  loadComments(recipeId: Signal<number>, sortDirection: Signal<CommentSortDirection>) {
    return httpResource<CommentDto[]>(() => ({
      url: `${environment.apiHost}/api/recipes/${recipeId()}/comments`,
      params: { direction: sortDirection() },
    }));
  }

  createComment(recipeId: number, data: CreateCommentData): Observable<CommentDto> {
      return this.http.post<CommentDto>(
        `${environment.apiHost}/api/recipes/${recipeId}/comments`,
        data,
      );
  }

  createReply(
    recipeId: number,
    commentId: number,
    data: CreateCommentData,
  ): Observable<CommentDto> {
    return this.http.post<CommentDto>(
      `${environment.apiHost}/api/recipes/${recipeId}/comments/${commentId}/replies`,
      data,
    );
  }

  updateComment(
    recipeId: number,
    commentId: number,
    data: CreateCommentData,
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

  