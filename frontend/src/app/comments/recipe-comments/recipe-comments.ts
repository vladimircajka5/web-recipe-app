import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { Component, DestroyRef, inject, input, signal, computed } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormField, form, validate } from '@angular/forms/signals';
import { finalize } from 'rxjs';

import { AuthService } from '../../auth/auth.service';
import { CommentService } from '../comment.service';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe';
import type { CommentDto, CommentSortDirection } from '../comment.model';
import { environment } from '../../../env/environment';
import { RecipeMediaEditor } from '../../recipes/recipe-media-editor/recipe-media-editor'; 

@Component({
  selector: 'app-recipe-comments',
  imports: [DatePipe, NgTemplateOutlet, FormField, ReportRecipe, RecipeMediaEditor],
  templateUrl: './recipe-comments.html',
  styleUrl: './recipe-comments.css',
})
export class RecipeComments {
  readonly recipeId = input.required<number>();

  private readonly commentService = inject(CommentService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly model = signal({ text: '' });
  private readonly editModel = signal({ text: '' });
  private readonly replyModel = signal({ text: '' });

  protected readonly currentUser = inject(AuthService).currentUser;
  protected readonly sortDirection = signal<CommentSortDirection>('DESC');
  protected readonly commentsRequest = this.commentService.loadComments(
    this.recipeId,
    this.sortDirection,
  );
  protected readonly commentsByParent = computed(() => {
    const groups = new Map<number | null, CommentDto[]>();

    if (this.commentsRequest.hasValue()) {
      for (const comment of this.commentsRequest.value()) {
        const parentId = comment.parentId ?? null;
        const siblings = groups.get(parentId);

        if (siblings) {
          siblings.push(comment);
        } else {
          groups.set(parentId, [comment]);
        }
      }
    }

    return groups;
  });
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
  protected readonly editPhotoUrls = signal<string[]>([]);
  protected readonly commentActionPending = signal(false);
  protected readonly commentActionError = signal<string | null>(null);

  protected readonly editForm = form(this.editModel, (path) => {
    validate(path.text, ({ value }) =>
      value().trim() ? null : { kind: 'blank', message: 'Enter a comment.' },
    );
  });

  protected readonly replyingToId = signal<number | null>(null);
  protected readonly collapsedReplyIds = signal<ReadonlySet<number>>(new Set());
  protected readonly replyError = signal<string | null>(null);

  protected readonly replyForm = form(this.replyModel, (path) => {
    validate(path.text, ({ value }) =>
      value().trim() ? null : { kind: 'blank', message: 'Enter a reply.' },
    );
  });
  protected readonly pending = signal(false);
  protected readonly saveError = signal<string | null>(null);

  protected readonly selectedCommentId = signal<number | null>(null);

  protected openCommentReport(commentId: number, dialog: HTMLDialogElement): void {
    this.selectedCommentId.set(commentId);
    dialog.showModal();
  }

  protected submit(event: Event, photoEditor: RecipeMediaEditor): void {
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
        .createComment(this.recipeId(), { text: this.model().text.trim() }, photoEditor.photoFiles())      
        .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pending.set(false)),
      )
      .subscribe({
        next: () => {
          this.commentForm().reset({ text: '' });
          photoEditor.clearPhotos();
          this.commentsRequest.reload();
        },
        error: () => this.saveError.set('Could not post your comment. Try again.'),
      });
  }

  protected setRepliesExpanded(commentId: number, expanded: boolean): void {
    const collapsed = new Set(this.collapsedReplyIds());

    if (expanded) {
      collapsed.delete(commentId);
    } else {
      collapsed.add(commentId);
    }

    this.collapsedReplyIds.set(collapsed);
  }

  protected startReply(commentId: number): void {
    this.replyForm().reset({ text: '' });
    this.replyError.set(null);
    this.replyingToId.set(commentId);
  }

  protected cancelReply(): void {
    this.replyingToId.set(null);
    this.replyError.set(null);
  }

  protected submitReply(event: Event, photos: File[]): void {
    event.preventDefault();

    const parentId = this.replyingToId();
    if (
      parentId === null ||
      !this.currentUser() ||
      !this.replyForm().valid() ||
      this.pending() ||
      this.commentActionPending() ||
      this.commentsRequest.isLoading()
    ) {
      return;
    }

    this.replyError.set(null);
    this.commentActionPending.set(true);

    this.commentService
      .createReply(this.recipeId(), parentId, { text: this.replyModel().text.trim() }, photos)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.commentActionPending.set(false)),
      )
      .subscribe({
        next: () => {
          this.setRepliesExpanded(parentId, true);
          this.cancelReply();
          this.commentsRequest.reload();
        },
        error: () => this.replyError.set('Could not post your reply. Try again.'),
      });
  }

  protected startEdit(comment: CommentDto): void {
    this.commentActionError.set(null);
    this.editForm().reset({ text: comment.text });
    this.editPhotoUrls.set(comment.photoIds.map((photoId) => this.commentPhotoUrl(photoId)));
    this.editingCommentId.set(comment.id);
  }

  protected cancelEdit(): void {
    this.editingCommentId.set(null);
    this.commentActionError.set(null);
  }

  protected saveEdit(event: Event, comment: CommentDto, photoEditor: RecipeMediaEditor): void {
    event.preventDefault();

    if (
      this.editingCommentId() !== comment.id ||
      this.pending() ||
      this.commentActionPending() ||
      !this.editForm().valid()
    ) {
      return;
    }

    const retainedPhotoUrls = new Set(photoEditor.retainedPhotoUrls());
    const removedPhotoIds = comment.photoIds.filter(
      (photoId) => !retainedPhotoUrls.has(this.commentPhotoUrl(photoId)),
    );

    this.commentActionPending.set(true);
    this.commentActionError.set(null);

    this.commentService
      .updateComment(this.recipeId(), comment.id, {
        text: this.editModel().text.trim(),
        removedPhotoIds,
      })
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
          
          if (this.replyingToId() === commentId) {
            this.cancelReply();
          }
          dialog.close();
          this.commentsRequest.reload();
        },
        error: () => this.deleteError.set('Could not delete the comment. Try again.'),
      });
  }

  protected commentPhotoUrl(photoId: string): string {
    return `${environment.apiHost}/api/recipes/${this.recipeId()}/media/${photoId}`;
  }
}
  