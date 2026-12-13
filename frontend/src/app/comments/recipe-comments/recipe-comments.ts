import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormField, form, validate } from '@angular/forms/signals';
import { finalize } from 'rxjs';

import { AuthService } from '../../auth/auth.service';
import { CommentService } from '../comment.service';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe';
import type { CommentDto, CommentSortDirection } from '../comment.model'; 

@Component({
  selector: 'app-recipe-comments',
  imports: [DatePipe, FormField, ReportRecipe],
  templateUrl: './recipe-comments.html',
  styleUrl: './recipe-comments.css',
})
export class RecipeComments {
  readonly recipeId = input.required<number>();

  private readonly commentService = inject(CommentService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly model = signal({ text: '' });
  private readonly editModel = signal({ text: '' });

  protected readonly currentUser = inject(AuthService).currentUser;
  protected readonly sortDirection = signal<CommentSortDirection>('DESC');
  protected readonly commentsRequest = this.commentService.loadComments(
    this.recipeId,
    this.sortDirection,
  );
  protected readonly commentToDeleteId = signal<number | null>(null);
  protected readonly deleteError = signal<string | null>(null);

  protected changeSort(value: string): void {
    if (value === 'ASC' || value === 'DESC') {
      this.sortDirection.set(value);
    }
  }

  protected readonly commentForm = form(this.model, (path) => {
    validate(path.text, ({ value }) =>
      value().trim() ? null : { kind: 'blank', message: 'Enter a comment.' },
    );
  });

  protected readonly editingCommentId = signal<number | null>(null);
  protected readonly commentActionPending = signal(false);
  protected readonly commentActionError = signal<string | null>(null);

  protected readonly editForm = form(this.editModel, (path) => {
    validate(path.text, ({ value }) =>
      value().trim() ? null : { kind: 'blank', message: 'Enter a comment.' },
    );
  });

  protected readonly pending = signal(false);
  protected readonly saveError = signal<string | null>(null);

  protected readonly selectedCommentId = signal<number | null>(null);

  protected openCommentReport(commentId: number, dialog: HTMLDialogElement): void {
    this.selectedCommentId.set(commentId);
    dialog.showModal();
  }

  protected submit(event: Event): void {
    event.preventDefault();

    if (
      !this.commentForm().valid() ||
      this.pending() ||
      this.commentActionPending() ||
      this.commentsRequest.isLoading()
    ) {
      return;
    }

    this.pending.set(true);
    this.saveError.set(null);

    this.commentService
      .createComment(this.recipeId(), { text: this.model().text.trim() })
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false)),
      )
      .subscribe({
        next: () => {
          this.commentForm().reset({ text: '' });
          this.commentsRequest.reload();
        },
        error: () => this.saveError.set('Could not post your comment. Try again.'),
      });
  }

  protected startEdit(comment: CommentDto): void {
  this.commentActionError.set(null);
  this.editForm().reset({ text: comment.text });
  this.editingCommentId.set(comment.id);
}

protected cancelEdit(): void {
  this.editingCommentId.set(null);
  this.commentActionError.set(null);
}

protected saveEdit(event: Event): void {
  event.preventDefault();

  const commentId = this.editingCommentId();
  if (
    commentId === null ||
    this.pending() ||
    this.commentActionPending() ||
    !this.editForm().valid()
  ) {
    return;
  }

  this.commentActionPending.set(true);
  this.commentActionError.set(null);

  this.commentService
    .updateComment(this.recipeId(), commentId, { text: this.editModel().text.trim() })
    .pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.commentActionPending.set(false)),
    )
    .subscribe({
      next: () => {
        this.editingCommentId.set(null);
        this.commentsRequest.reload();
      },
      error: () => this.commentActionError.set('Could not save your changes. Try again.'),
    });
}

protected openDeleteCommentDialog(commentId: number, dialog: HTMLDialogElement): void {
  if (this.pending() || this.commentActionPending()) {
    return;
  }

  this.commentToDeleteId.set(commentId);
  this.deleteError.set(null);
  dialog.showModal();
}

protected confirmDeleteComment(dialog: HTMLDialogElement): void {
  const commentId = this.commentToDeleteId();

  if (commentId === null || this.commentActionPending()) {
    return;
  }

  this.commentActionPending.set(true);
  this.deleteError.set(null);

  this.commentService
    .deleteComment(this.recipeId(), commentId)
    .pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.commentActionPending.set(false)),
    )
    .subscribe({
      next: () => {
        if (this.editingCommentId() === commentId) {
          this.editingCommentId.set(null);
        }

        dialog.close();
        this.commentsRequest.reload();
      },
      error: () => this.deleteError.set('Could not delete the comment. Try again.'),
    });
  }
}