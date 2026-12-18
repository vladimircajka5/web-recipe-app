import { Component, inject, signal, DestroyRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';

import { AuthService } from '../../auth/auth.service';
import { AdminUserService } from '../admin-user.service';

import type {
  AdminUserData,
  AdminUserQuery,
} from '../admin-user.model';

// Manages user searches, pagination and administrator roles.
@Component({
  selector: 'app-user-management',
  imports: [RouterLink],
  templateUrl: './user-management.html',
  styleUrl: './user-management.css',
})
export class UserManagement {

  // ===== Dependencies =====

  private readonly adminUserService = inject(AdminUserService);
  private readonly destroyRef = inject(DestroyRef);


  // ===== View state =====

  protected readonly confirmingId = signal<number | null>(null);

  protected readonly currentUser =
    inject(AuthService).currentUser;

  protected readonly query = signal<AdminUserQuery>({
    search: '',
    page: 0,
  });

  protected readonly users =
    this.adminUserService.loadUsers(this.query);

  protected readonly updatingId =
    signal<number | null>(null);

  protected readonly actionError =
    signal<string | null>(null);


  // ===== Search and pagination =====

  protected changeSearch(search: string): void {
    this.confirmingId.set(null);
    this.actionError.set(null);

    this.query.set({
      search,
      page: 0,
    });
  }

  protected changePage(page: number): void {
    this.confirmingId.set(null);
    if (!this.users.hasValue()) {
      return;
    }

    if (page < 0 || page >= this.users.value().totalPages) {
      return;
    }

    this.actionError.set(null);

    this.query.update((query) => ({
      ...query,
      page,
    }));
  }


  // ===== Administrator role management =====

  protected isAdmin(user: AdminUserData): boolean {
    return user.roles.includes('ROLE_ADMIN');
  }

  protected changeRole(user: AdminUserData): void {
    if (this.updatingId() !== null || this.users.isLoading()) {
      return;
    }

    const isAdmin = this.isAdmin(user);

    if (isAdmin && this.currentUser()?.id === user.id) {
      return;
    }

    if (isAdmin && this.confirmingId() !== user.id) {
      this.confirmingId.set(user.id);
      return;
    }

    this.confirmingId.set(null);

    this.updatingId.set(user.id);
    this.actionError.set(null);

    const request = this.adminUserService.updateAdminRole(user.id, !isAdmin);

    request.pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.updatingId.set(null))
    ).subscribe({
      next: () => {
        this.users.reload();
      },

      error: (error: HttpErrorResponse) => {
        if (error.status === 403) {
          this.actionError.set(
            'Administrator privileges are required.'
          );
        } else {
          this.actionError.set(
            'Could not update the user role. Please try again.'
          );
        }
      },
    });
  }
}
