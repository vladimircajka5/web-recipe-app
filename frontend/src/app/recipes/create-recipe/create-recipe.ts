import { AuthService } from '../../auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal, computed, viewChildren, type OnInit } from '@angular/core';

import { FormField, form, applyEach, maxLength, min, required, validate } from '@angular/forms/signals';

import { Router, RouterLink } from '@angular/router';

import { RecipeMediaEditor } from '../recipe-media-editor/recipe-media-editor';
import { RecipeOriginMap } from '../recipe-origin-map/recipe-origin-map';
import { RecipeService } from '../recipe.service';
import { IngredientService } from '../../ingredients/ingredient.service';
import type { IngredientOption } from '../../ingredients/ingredient.model';

import type {
  CreateRecipeData,
  CreateRecipeIngredientData,
  CreateRecipeStepData,
  PreparationType,
  RecipeDetailDto,
  RecipeOriginCoordinates,
} from '../recipe.model';
import { getHttpErrorMessage } from '../../shared/http-error-message';

interface RecipeIngredientFormData {
  ingredientId: string;
  quantity: number | null;
  unitId: string;
}

interface RecipeStepFormData {
  key: number;
  title: string;
  description: string;
  preparationType: PreparationType;
  duration: number | null;
  photoUrls: string[];
}

type RecipeFormMode = 'create' | 'edit' | 'modify';

interface RecipeFormData {
  name: string;
  modificationDescription: string;
  description: string;
  mealTypeId: string;
  dishTypeId: string;
  dietaryTypeId: string;
  servings: number;
  preparationTime: number;
  origin: string;
  originStory: string;
  ingredients: RecipeIngredientFormData[];
  steps: RecipeStepFormData[];
}

// Handles recipe creation, editing and modification, including ingredients, steps and media.
@Component({
  selector: 'app-create-recipe',
  imports: [FormField, RouterLink, RecipeMediaEditor, RecipeOriginMap],
  templateUrl: './create-recipe.html',
  styleUrl: './create-recipe.css',
})
export class CreateRecipe implements OnInit {

  // ===== Dependencies =====

  private readonly authService = inject(AuthService);
  private readonly recipeService = inject(RecipeService);
  private readonly ingredientService = inject(IngredientService);
  private readonly router = inject(Router);


  // ===== Identity and recipe state =====

  protected readonly currentUser = this.authService.currentUser;

  readonly id = input<string>();
  readonly mode = input<RecipeFormMode>('create');

  protected readonly editing = computed<boolean>(() => this.mode() === 'edit');
  protected readonly modifying = computed<boolean>(() => this.mode() === 'modify');

  protected readonly existingRecipe = signal<RecipeDetailDto | null>(null);

  protected readonly showModificationDescription = computed<boolean>(() =>
    this.modifying() || (this.editing() && this.existingRecipe()?.originalRecipeId != null),
  );
  protected readonly originCoordinates = signal<RecipeOriginCoordinates | null>(null);
  private readonly originCoordinatesChanged = signal(false);
  
  protected readonly loadingRecipe = signal<boolean>(false);
  protected readonly loadError = signal<string | null>(null);

  protected readonly initialPhotos = computed<string[]>(() => {
    const recipe = this.existingRecipe();
    const photos: string[] = [];

    if (recipe) {
      if (recipe.mainPhotoUrl) {
        photos.push(recipe.mainPhotoUrl);
      }

      photos.push(...recipe.additionalPhotoUrls);
    }

    return photos;
  });


  // ===== Reference data =====

  protected readonly mealTypes = this.recipeService.loadMealTypes();
  protected readonly dishTypes = this.recipeService.loadDishTypes();
  protected readonly dietaryTypes = this.recipeService.loadDietaryTypes();

  protected readonly ingredients = this.ingredientService.loadIngredients(signal<boolean>(true));

  protected readonly measurementUnits = this.ingredientService.loadMeasurementUnits();

  protected readonly preparationTypes: PreparationType[] = [
    'BOILING',
    'BAKING',
    'FRYING',
    'STEWING',
    'GRILLING',
    'BREADING',
    'STEAMING',
    'NO_HEAT',
    'OTHER',
  ];


  // ===== Form state and media editors =====

  private nextStepKey = 0;

  private readonly stepEditors = viewChildren<RecipeMediaEditor>('stepMedia');

  private readonly model = signal<RecipeFormData>({
    name: '',
    modificationDescription: '',
    description: '',
    mealTypeId: '',
    dishTypeId: '',
    dietaryTypeId: '',
    servings: 1,
    preparationTime: 1,
    origin: '',
    originStory: '',
    ingredients: [],
    steps: [],
  });

  protected readonly displayedOriginCoordinates = computed<RecipeOriginCoordinates | null>(() => {
    if (this.modifying() && !this.originCoordinatesChanged() && !this.originMatchesSource()) {
      return null;
    }

    return this.originCoordinates();
  });

  protected readonly recipeForm = form(this.model, (path) => {
    required(path.name);
    maxLength(path.name, 255);

    required(path.description);
    maxLength(path.description, 2000);
    maxLength(path.modificationDescription, 2000);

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
      required(item.ingredientId, { message: 'Select an ingredient.' });

      validate(item.quantity, ({ value }) => {
        const quantity = value();

        if (quantity !== null && (!Number.isFinite(quantity) || quantity <= 0)) {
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

    applyEach(path.steps, (step) => {
      maxLength(step.title, 255);
      maxLength(step.description, 2000);

      required(step.preparationType);

      required(step.duration, {
        when: ({ valueOf }) => this.requiresDuration(valueOf(step.preparationType)),
        message: 'Duration is required for this preparation type.',
      });

      validate(step.duration, ({ value }) => {
        const duration = value();

        if (duration !== null && (!Number.isInteger(duration) || duration <= 0)) {
          return {
            kind: 'invalidDuration',
            message: 'Enter a positive whole number of minutes.',
          };
        }

        return null;
      });
    });
  });


  // ===== Submission state =====

  protected readonly pending = signal<boolean>(false);
  protected readonly saveError = signal<string | null>(null);


  // ===== Initialization =====

  ngOnInit(): void {
    const id = this.id();

    if (!this.editing() && !this.modifying()) {
      return;
    }

    if (!id || !/^[1-9]\d*$/.test(id)) {
      this.loadError.set('Recipe not found.');
      return;
    }

    this.loadingRecipe.set(true);

    this.recipeService.getRecipe(id).subscribe({
      next: recipe => {
        if (this.editing() && recipe.authorId !== this.currentUser()?.id) {
          this.loadError.set('You cannot edit this recipe.');
        } else {
          this.populateForm(recipe);
          this.existingRecipe.set(recipe);
        }

        this.loadingRecipe.set(false);
      },

      error: (error: HttpErrorResponse) => {
        this.loadError.set(error.status === 404 ? 'Recipe not found.' : 'Could not load recipe.');

        this.loadingRecipe.set(false);
      },
    });
  }

  protected onOriginCoordinatesChange(
    coordinates: RecipeOriginCoordinates | null,
  ): void {
    if (this.pending()) {
      return;
    }

    this.originCoordinates.set(coordinates);
    this.originCoordinatesChanged.set(true);
  }

  private populateForm(recipe: RecipeDetailDto): void {

    this.originCoordinates.set(
      recipe.originLatitude != null && recipe.originLongitude != null
        ? {
            latitude: recipe.originLatitude,
            longitude: recipe.originLongitude,
          }
        : null,
    );

    this.originCoordinatesChanged.set(false);

    const ingredients: RecipeIngredientFormData[] = [];
    const steps: RecipeStepFormData[] = [];

    for (const ingredient of recipe.ingredients) {
      ingredients.push({
        ingredientId: String(ingredient.ingredientId),
        quantity: ingredient.quantity,
        unitId: ingredient.unitId === null ? '' : String(ingredient.unitId),
      });
    }

    for (const step of recipe.steps) {
      steps.push({
        key: this.nextStepKey++,
        title: step.title ?? '',
        description: step.description ?? '',
        preparationType: step.preparationType,
        duration: step.duration,
        photoUrls: [...step.photoUrls],
      });
    }

    this.model.set({
      name: recipe.name,
      modificationDescription: this.editing() ? recipe.modificationDescription ?? '' : '',
      description: recipe.description,
      mealTypeId: String(recipe.mealTypeId),
      dishTypeId: String(recipe.dishTypeId),
      dietaryTypeId: String(recipe.dietaryTypeId),
      servings: recipe.servings,
      preparationTime: recipe.preparationTime,
      origin: recipe.origin ?? '',
      originStory: recipe.originStory ?? '',
      ingredients: ingredients,
      steps: steps,
    });
  }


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

  protected selectDefaultUnit(index: number, ingredientId: string): void {
    const ingredient = this.findIngredient(ingredientId);
    const unitId = ingredient ? String(ingredient.defaultUnitId) : '';

    this.recipeForm.ingredients[index].unitId().value.set(unitId);
  }

  protected isBranded(ingredientId: string): boolean {
    return this.findIngredient(ingredientId)?.kind === 'BRANDED';
  }

  private findIngredient(ingredientId: string): IngredientOption | undefined {
    if (!this.ingredients.hasValue()) {
      return undefined;
    }

    for (const ingredient of this.ingredients.value()) {
      if (ingredient.id === Number(ingredientId)) {
        return ingredient;
      }
    }

    return undefined;
  }


  // ===== Preparation steps =====

  protected requiresDuration(type: PreparationType): boolean {
    return type !== 'NO_HEAT' && type !== 'OTHER';
  }

  protected addStep(): void {
    const step: RecipeStepFormData = {
      key: this.nextStepKey++,
      title: '',
      description: '',
      preparationType: 'NO_HEAT',
      duration: null,
      photoUrls: [],
    };

    this.model.update(model => ({
      ...model,
      steps: [...model.steps, step],
    }));
  }

  protected removeStep(index: number): void {
    this.model.update(model => {
      const steps = [...model.steps];

      steps.splice(index, 1);

      return {
        ...model,
        steps: steps,
      };
    });
  }

  protected moveStep(index: number, direction: number): void {
    const target = index + direction;

    if (target < 0 || target >= this.model().steps.length) {
      return;
    }

    this.model.update(model => {
      const steps = [...model.steps];

      const step = steps[index];

      steps[index] = steps[target];
      steps[target] = step;

      return {
        ...model,
        steps: steps,
      };
    });
  }


  // ===== Save recipe =====

  protected submit(event: Event, media: RecipeMediaEditor, dialog: HTMLDialogElement): void {
    event.preventDefault();

    if (!this.canSave(media)) {
      return;
    }

    if (this.editing()) {
      dialog.showModal();
    } else {
      this.saveRecipe(media);
    }
  }

  protected saveRecipe(media: RecipeMediaEditor): void {
    if (!this.canSave(media)) {
      return;
    }

    const id = this.editing() ? this.id() : undefined;

    if (this.editing() && (!id || this.existingRecipe()?.authorId !== this.currentUser()?.id)) {
      return;
    }

    const ingredients = this.buildIngredients();
    const preparation = this.buildPreparationSteps();

    if (preparation === null) {
      return;
    }

    const data = this.buildRecipeData(media, ingredients, preparation.steps);
    const stepPhotos = preparation.stepPhotos;

    this.pending.set(true);
    this.saveError.set(null);

    const request = id
      ? this.recipeService.updateRecipe(id, data, media.files(), stepPhotos)
      : this.recipeService.createRecipe(data, media.files(), stepPhotos);

    request.subscribe({
      next: recipe => {
        this.router.navigate(['/recipes', recipe.id]);
      },

      error: (error: HttpErrorResponse) => {
        if (error.status === 400 || error.status === 422) {
          this.saveError.set(getHttpErrorMessage(error, 'Invalid recipe data.'));
        } else if (error.status === 403) {
          this.saveError.set(this.editing() ? 'You cannot edit this recipe.' : 'You cannot create this recipe.');
        } else if (error.status === 404) {
          this.saveError.set('Recipe or referenced entity not found.');
        } else if (error.status === 413) {
          this.saveError.set('The uploaded files are too large.');
        } else if (error.status === 503) {
          this.saveError.set(
            getHttpErrorMessage(
              error,
              'The location service is unavailable. The recipe was not saved. Try again later.'
            )
          );
        } else {
          this.saveError.set('Could not save recipe.');
        }

        this.pending.set(false);
      },
    });
  }

  protected canSave(media: RecipeMediaEditor): boolean {
    if ((this.editing() || this.modifying()) && !this.existingRecipe()) {
      return false;
    }

    return this.recipeForm().valid() && media.valid() && !this.pending();
  }


  // ===== Request mapping =====

  private buildIngredients(): CreateRecipeIngredientData[] {
    const ingredients: CreateRecipeIngredientData[] = [];

    for (const ingredient of this.model().ingredients) {
      ingredients.push({
        ingredientId: Number(ingredient.ingredientId),
        quantity: ingredient.quantity,
        unitId: ingredient.quantity === null || ingredient.unitId === '' ? null : Number(ingredient.unitId),
      });
    }

    return ingredients;
  }

  private buildPreparationSteps(): { steps: CreateRecipeStepData[]; stepPhotos: File[] } | null {
    const steps: CreateRecipeStepData[] = [];
    const stepPhotos: File[] = [];

    const formSteps = this.model().steps;
    const editors = this.stepEditors();

    if (editors.length !== formSteps.length) {
      this.saveError.set('Could not read preparation steps.');
      return null;
    }

    for (let i = 0; i < formSteps.length; i++) {
      const step = formSteps[i];
      const photos = editors[i].photoFiles();

      steps.push({
        title: step.title.trim() || null,
        description: step.description.trim() || null,
        preparationType: step.preparationType,
        duration: step.duration,
        photoCount: photos.length,
        retainedPhotoUrls: editors[i].retainedPhotoUrls(),
      });

      stepPhotos.push(...photos);
    }

    return { steps, stepPhotos };
  }

  private originMatchesSource(): boolean {
    const source = this.existingRecipe();

    return source !== null && this.model().origin.trim() === (source.origin ?? '').trim();
  }

  private buildRecipeData(
    media: RecipeMediaEditor,
    ingredients: CreateRecipeIngredientData[],
    steps: CreateRecipeStepData[]
  ): CreateRecipeData {
    const model = this.model();
    const coordinates = this.originCoordinates();
    const source = this.existingRecipe();
    const copyOriginalOrigin = this.modifying() && this.originMatchesSource();
    const includeCoordinates = this.originCoordinatesChanged() || (copyOriginalOrigin && coordinates !== null);

    return {
      originalRecipeId: this.modifying() ? source?.id ?? null : source?.originalRecipeId ?? null,
      modificationDescription: model.modificationDescription.trim() || null,
      name: model.name.trim(),
      description: model.description.trim(),
      mealTypeId: Number(model.mealTypeId),
      dishTypeId: Number(model.dishTypeId),
      dietaryTypeId: Number(model.dietaryTypeId),
      servings: model.servings,
      preparationTime: model.preparationTime,
      origin: model.origin.trim() || null,

      ...(copyOriginalOrigin && source
        ? {
            originCountry: source.originCountry,
            originRegion: source.originRegion,
            originCity: source.originCity,
          }
        : {}),

      ...(includeCoordinates
        ? {
            originLatitude: coordinates?.latitude ?? null,
            originLongitude: coordinates?.longitude ?? null,
          }
        : {}),

      originStory: model.originStory.trim() || null,
      ingredients,
      steps,
      videoUrl: media.videoUrl(),
      retainedPhotoUrls: media.retainedPhotoUrls(),
      retainedVideoUrl: media.retainedVideoUrl(),
    };
  }
}
