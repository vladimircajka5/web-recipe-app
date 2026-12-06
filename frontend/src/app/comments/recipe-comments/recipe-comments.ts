import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormField, form, validate } from '@angular/forms/signals';
import { finalize } from 'rxjs';

import { AuthService } from '../../auth/auth.service';
import { CommentService } from '../comment.service';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe'; 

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

  protected readonly currentUser = inject(AuthService).currentUser;
  protected readonly commentsRequest = this.commentService.loadComments(this.recipeId);

  protected readonly commentForm = form(this.model, (path) => {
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

    if (!this.commentForm().valid() || this.pending()) {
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
}