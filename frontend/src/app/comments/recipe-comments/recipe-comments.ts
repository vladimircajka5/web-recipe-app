import { DatePipe, NgTemplateOutlet } from '@angular/common';
import { Component, DestroyRef, inject, input, signal, computed, type WritableSignal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormField, form, validate } from '@angular/forms/signals';
import { finalize, type Observable } from 'rxjs';

import { AuthService } from '../../auth/auth.service';
import { CommentService } from '../comment.service';
import { ReportRecipe } from '../../reports/report-recipe/report-recipe';
import type { CommentDto, CommentSortDirection } from '../comment.model';
import { environment } from '../../../env/environment';
import { RecipeMediaEditor } from '../../recipes/recipe-media-editor/recipe-media-editor';
import { CommentComposer, type CommentDraft } from '../comment-composer/comment-composer';

type CommentWriteAction = 'post' | 'reply' | 'edit' | 'delete';

@Component({
  selector: 'app-recipe-comments',
  imports: [DatePipe, NgTemplateOutlet, FormField, ReportRecipe, RecipeMediaEditor, CommentComposer],
  templateUrl: './recipe-comments.html',
  styleUrls: ['../comment-form.css', './recipe-comments.css'],
})
export class RecipeComments {
  readonly recipeId = input.required<number>();

  private readonly commentService = inject(CommentService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly editModel = signal({ text: '' });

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

  protected readonly editingCommentId = signal<number | null>(null);
  protected readonly editPhotoUrls = signal<string[]>([]);
  protected readonly commentActionError = signal<string | null>(null);

  protected readonly editForm = form(this.editModel, (path) => {
    validate(path.text, ({ value }) =>
      value().trim() ? null : { kind: 'blank', message: 'Enter a comment.' },
    );
  });

  protected readonly replyingToId = signal<number | null>(null);
  protected readonly collapsedReplyIds = signal<ReadonlySet<number>>(new Set());
  protected readonly replyError = signal<string | null>(null);

  protected readonly pendingAction = signal<CommentWriteAction | null>(null);
  protected readonly writePending = computed(() => this.pendingAction() !== null);
  protected readonly saveError = signal<string | null>(null);

  protected readonly selectedCommentId = signal<number | null>(null);
  protected readonly photoPreview = signal<{ url: string; alt: string } | null>(null);

  protected openCommentReport(commentId: number, dialog: HTMLDialogElement): void {
    this.selectedCommentId.set(commentId);
    dialog.showModal();
  }

  protected postComment({ text, photos }: CommentDraft, composer: CommentComposer): void {
    if (this.writePending() || this.commentsRequest.isLoading()) {
      return;
    }

    this.runCommentWrite(
      this.commentService.createComment(this.recipeId(), { text }, photos),
      'post',
      this.saveError,
      'Could not post your comment. Try again.',
      () => composer.reset(),
    );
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
    this.replyError.set(null);
    this.replyingToId.set(commentId);
  }

  protected cancelReply(): void {
    this.replyingToId.set(null);
    this.replyError.set(null);
  }

  protected postReply(parentId: number, { text, photos }: CommentDraft): void {
    if (
      this.replyingToId() !== parentId ||
      !this.currentUser() ||
      this.writePending() ||
      this.commentsRequest.isLoading()
    ) {
      return;
    }

    this.runCommentWrite(
      this.commentService.createReply(this.recipeId(), parentId, { text }, photos),
      'reply',
      this.replyError,
      'Could not post your reply. Try again.',
      () => {
        this.setRepliesExpanded(parentId, true);
        this.cancelReply();
      },
    );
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
      this.writePending() ||
      !this.editForm().valid()
    ) {
      return;
    }

    const retainedPhotoUrls = new Set(photoEditor.retainedPhotoUrls());
    const removedPhotoIds = comment.photoIds.filter(
      (photoId) => !retainedPhotoUrls.has(this.commentPhotoUrl(photoId)),
    );

    const data = {
      text: this.editModel().text.trim(),
      removedPhotoIds,
    };
    this.runCommentWrite(
      this.commentService.updateComment(this.recipeId(), comment.id, data),
      'edit',
      this.commentActionError,
      'Could not save your changes. Try again.',
      () => this.editingCommentId.set(null),
    );
  }

  protected openDeleteCommentDialog(commentId: number, dialog: HTMLDialogElement): void {
    if (this.writePending()) {
      return;
    }

    this.commentToDeleteId.set(commentId);
    this.deleteError.set(null);
    dialog.showModal();
  }

  protected confirmDeleteComment(dialog: HTMLDialogElement): void {
    const commentId = this.commentToDeleteId();

    if (commentId === null || this.writePending()) {
      return;
    }

    this.runCommentWrite(
      this.commentService.deleteComment(this.recipeId(), commentId),
      'delete',
      this.deleteError,
      'Could not delete the comment. Try again.',
      () => {
        if (this.editingCommentId() === commentId) {
          this.editingCommentId.set(null);
        }

        if (this.replyingToId() === commentId) {
          this.cancelReply();
        }
        dialog.close();
      },
    );
  }

  protected commentPhotoUrl(photoId: string): string {
    return `${environment.apiHost}/api/recipes/${this.recipeId()}/media/${photoId}`;
  }

  protected openPhotoPreview(url: string, alt: string, dialog: HTMLDialogElement): void {
    this.photoPreview.set({ url, alt });
    dialog.showModal();
  }

  private runCommentWrite(
    request: Observable<unknown>,
    action: CommentWriteAction,
    error: WritableSignal<string | null>,
    errorMessage: string,
    onSuccess: () => void,
  ): void {
    this.pendingAction.set(action);
    error.set(null);

    request
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.pendingAction.set(null)),
      )
      .subscribe({
        next: () => {
          onSuccess();
          this.commentsRequest.reload();
        },
        error: () => error.set(errorMessage),
      });
  }
}
