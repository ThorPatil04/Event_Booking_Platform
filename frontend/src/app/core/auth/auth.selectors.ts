import { createFeatureSelector, createSelector } from '@ngrx/store';
import { AuthState } from './auth.reducer';

export const selectAuthState = createFeatureSelector<AuthState>('auth');
export const selectAuthToken = createSelector(selectAuthState, s => s.token);
export const selectIsAuthenticated = createSelector(selectAuthToken, t => !!t);
export const selectUserRole = createSelector(selectAuthState, s => s.role);
