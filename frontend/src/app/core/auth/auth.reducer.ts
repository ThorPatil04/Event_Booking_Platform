import { createReducer, on } from '@ngrx/store';
import { login, loginSuccess, loginFailure, logout } from './auth.actions';

export interface AuthState {
  token: string | null;
  email: string | null;
  role: string | null;
  error: string | null;
  loading: boolean;
}

const initialState: AuthState = { token: null, email: null, role: null, error: null, loading: false };

export const authReducer = createReducer(
  initialState,
  on(login, state => ({ ...state, loading: true, error: null })),
  on(loginSuccess, (state, { token, email, role }) => ({ ...state, token, email, role, loading: false })),
  on(loginFailure, (state, { error }) => ({ ...state, error, loading: false })),
  on(logout, () => initialState)
);
