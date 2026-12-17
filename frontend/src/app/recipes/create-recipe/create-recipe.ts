import { AuthService } from '../../auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';

import {
  FormField,
  form,
  applyEach,
  maxLength,
  min,
  required,
  validate,
} from '@angular/forms/signals';

import { Router, RouterLink } from '@angular/router';

import { RecipeMediaEditor } from '../recipe-media-editor/recipe-media-editor';
import { RecipeService } from '../recipe.service';
import { IngredientService } from '../../ingredients/ingredient.service';

import type {
  CreateRecipeData,
  CreateRecipeIngredientData,
} from '../recipe.model';

interface RecipeIngredientFormData {
  ingredientId: string;
  quantity: number | null;
  unitId: string;
}

@Component({
  selector: 'app-create-recipe',
  imports: [FormField, RouterLink, RecipeMediaEditor],
  templateUrl: './create-recipe.html',
  styleUrl: './create-recipe.css',
})
export class CreateRecipe {

  private readonly authService = inject(AuthService);

  protected readonly currentUser = this.authService.currentUser;

  private readonly recipeService = inject(RecipeService);
  private readonly ingredientService = inject(IngredientService);
  private readonly router = inject(Router);

  protected readonly mealTypes = this.recipeService.loadMealTypes();
  protected readonly dishTypes = this.recipeService.loadDishTypes();
  protected readonly dietaryTypes = this.recipeService.loadDietaryTypes();

  protected readonly ingredients =
    this.ingredientService.loadIngredients(signal(true));

  protected readonly measurementUnits =
    this.ingredientService.loadMeasurementUnits();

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
    ingredients: [] as RecipeIngredientFormData[],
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

        return {
          kind: 'blank',
          message: 'Name cannot be blank.',
        };
      }

      return null;
    });

    validate(path.description, ({ value }) => {

      if (value().length > 0 && value().trim().length === 0) {

        return {
          kind: 'blank',
          message: 'Description cannot be blank.',
        };
      }

      return null;
    });

    applyEach(path.ingredients, (item) => {

      required(item.ingredientId, {
        message: 'Select an ingredient.',
      });

      validate(item.quantity, ({ value }) => {

        const quantity = value();

        if (
          quantity !== null &&
          (!Number.isFinite(quantity) || quantity <= 0)
        ) {

          return {
            kind: 'invalidQuantity',
            message: 'Quantity must be positive.',
          };
        }

        return null;
      });

      required(item.unitId, {
        when: ({ valueOf }) => valueOf(item.quantity) !== null,
        message: 'Select a measurement unit.',
      });
    });
  });

  protected readonly pending = signal(false);
  protected readonly saveError = signal<string | null>(null);


  // ===== Ingredients =====

  protected addIngredient(): void {

    this.model.update(model => ({
      ...model,
      ingredients: [
        ...model.ingredients,
        {
          ingredientId: '',
          quantity: null,
          unitId: '',
        },
      ],
    }));
  }

  protected removeIngredient(index: number): void {

    this.model.update(model => {

      const ingredients = [...model.ingredients];

      ingredients.splice(index, 1);

      return {
        ...model,
        ingredients: ingredients,
      };
    });
  }

  protected selectDefaultUnit(
    index: number,
    ingredientId: string
  ): void {

    let unitId = '';

    if (this.ingredients.hasValue()) {

      for (const ingredient of this.ingredients.value()) {

        if (ingredient.id === Number(ingredientId)) {

          unitId = String(ingredient.defaultUnitId);
          break;
        }
      }
    }

    this.recipeForm.ingredients[index].unitId().value.set(unitId);
  }

  protected isBranded(ingredientId: string): boolean {

    if (!this.ingredients.hasValue()) {
      return false;
    }

    for (const ingredient of this.ingredients.value()) {

      if (ingredient.id === Number(ingredientId)) {
        return ingredient.kind === 'BRANDED';
      }
    }

    return false;
  }


  // ===== Save recipe =====

  protected submit(event: Event, media: RecipeMediaEditor): void {

    event.preventDefault();

    if (
      !this.recipeForm().valid() ||
      !media.valid() ||
      this.pending()
    ) {
      return;
    }

    const ingredients: CreateRecipeIngredientData[] = [];

    for (const ingredient of this.model().ingredients) {

      ingredients.push({
        ingredientId: Number(ingredient.ingredientId),
        quantity: ingredient.quantity,
        unitId: ingredient.quantity === null ||
                ingredient.unitId === ''
          ? null
          : Number(ingredient.unitId),
      });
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
      ingredients: ingredients,
      videoUrl: media.videoUrl(),
    };

    this.pending.set(true);
    this.saveError.set(null);

    this.recipeService.createRecipe(data, media.files()).subscribe({

      next: (created) => {

        this.router.navigate(['/recipes', created.id]);
      },

      error: (error: HttpErrorResponse) => {

        if (error.status === 400) {

          this.saveError.set(
            error.error?.message || 'Invalid recipe data.'
          );

        } else if (error.status === 404) {

          this.saveError.set(
            'One or more referenced entities do not exist.'
          );

        } else if (error.status === 413) {

          this.saveError.set(
            'The uploaded files are too large.'
          );

        } else {

          this.saveError.set('Could not create recipe.');
        }

        this.pending.set(false);
      },
    });
  }
}