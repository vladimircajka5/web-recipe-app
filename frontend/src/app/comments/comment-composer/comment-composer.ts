import { Component, computed, input, output, signal, viewChild } from '@angular/core';
import { FormField, form, validate } from '@angular/forms/signals';

import { RecipeMediaEditor } from '../../recipes/recipe-media-editor/recipe-media-editor';

export interface CommentDraft {
  text: string;
  photos: readonly File[];
}

@Component({
  selector: 'app-comment-composer',
  imports: [FormField, RecipeMediaEditor],
  templateUrl: './comment-composer.html',
  styleUrls: ['../comment-form.css', './comment-composer.css'],
})
export class CommentComposer {
  readonly replyTo = input<string | null>(null);
  readonly busy = input(false);
  readonly posting = input(false);
  readonly loadingComments = input(false);
  readonly error = input<string | null>(null);
  readonly submitted = output<CommentDraft>();
  readonly cancelled = output<void>();

  private readonly model = signal({ text: '' });
  private readonly photoEditor = viewChild(RecipeMediaEditor);

  protected readonly draftForm = form(this.model, (path) => {
    validate(path.text, ({ value }) =>
      value().trim()
        ? null
        : { kind: 'blank', message: this.replyTo() === null ? 'Enter a comment.' : 'Enter a reply.' },
    );
  });
  
  protected readonly canSubmit = computed(
    () => this.draftForm().valid() && !this.busy() && !this.loadingComments(),
  );

  protected submit(event: Event, photoEditor: RecipeMediaEditor): void {
    event.preventDefault();

    if (!this.canSubmit()) {
      return;
    }

    this.submitted.emit({ text: this.model().text.trim(), photos: photoEditor.photoFiles() });
  }

  reset(): void {
    this.draftForm().reset({ text: '' });
    this.photoEditor()?.clearPhotos();
  }
}
