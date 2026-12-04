import { AuthService } from '../../auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  FormField,
  form,
  maxLength,
  min,
  required,
  validate,
} from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';

import { RecipeService } from '../recipe.service';
import type { CreateRecipeData } from '../recipe.model';

@Component({
  selector: 'app-create-recipe',
  imports: [FormField, RouterLink],
  templateUrl: './create-recipe.html',
  styleUrl: './create-recipe.css',
})
export class CreateRecipe {
  private readonly authService = inject(AuthService);

  protected readonly currentUser = this.authService.currentUser;

  private readonly recipeService = inject(RecipeService);
  private readonly router = inject(Router);

  protected readonly mealTypes = this.recipeService.loadMealTypes();
  protected readonly dishTypes = this.recipeService.loadDishTypes();
  protected readonly dietaryTypes = this.recipeService.loadDietaryTypes();

  private readonly model = signal({
    name: '',
    description: '',
    mealTypeId: '',
    dishTypeId: '',
    dietaryTypeId: '',
    servings: 1,
    preparationTime: 1,
    origin: '',
    originStory: '',
  });

  protected readonly recipeForm = form(this.model, (path) => {
    required(path.name);
    maxLength(path.name, 255);

    required(path.description);
    maxLength(path.description, 2000);

    required(path.mealTypeId);
    required(path.dishTypeId);
    required(path.dietaryTypeId);

    required(path.servings);
    required(path.preparationTime);
    min(path.servings, 1);
    min(path.preparationTime, 1);

    maxLength(path.origin, 255);
    maxLength(path.originStory, 2000);

    validate(path.name, ({ value }) => {
      if (value().length > 0 && value().trim().length === 0) {
        return { kind: 'blank', message: 'Name cannot be blank.' };
      }
      return null;
    });

    validate(path.description, ({ value }) => {
      if (value().length > 0 && value().trim().length === 0) {
        return { kind: 'blank', message: 'Description cannot be blank.' };
      }
      return null;
    });
  });

  protected readonly pending = signal(false);
  protected readonly saveError = signal<string | null>(null);

  protected submit(event: Event): void {
    event.preventDefault();

    if (!this.recipeForm().valid() || this.pending()) {
      return;
    }

    const data: CreateRecipeData = {
      name: this.model().name.trim(),
      description: this.model().description.trim(),
      mealTypeId: Number(this.model().mealTypeId),
      dishTypeId: Number(this.model().dishTypeId),
      dietaryTypeId: Number(this.model().dietaryTypeId),
      servings: this.model().servings,
      preparationTime: this.model().preparationTime,
      origin: this.model().origin.trim() || null,
      originStory: this.model().originStory.trim() || null,
    };

    this.pending.set(true);
    this.saveError.set(null);

    this.recipeService.createRecipe(data).subscribe({
      next: (created) => {
        this.router.navigate(['/recipes', created.id]);
      },
      error: (error: HttpErrorResponse) => {
        if (error.status === 400) {
          this.saveError.set('Invalid recipe data.');
        } else if (error.status === 404) {
          this.saveError.set('Author or selected classification not found.');
        } else {
          this.saveError.set('Could not create recipe.');
        }

        this.pending.set(false);
      },
    });
  }
}
