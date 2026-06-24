import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Store } from '@ngrx/store';
import { loginSuccess } from '../auth.actions';

interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  email: string;
  role: string;
}

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.component.html'
})
export class RegisterComponent {
  fullName = '';
  email = '';
  password = '';
  error = '';
  loading = false;

  constructor(private http: HttpClient, private store: Store, private router: Router) {}

  submit() {
    this.loading = true;
    this.error = '';

    this.http.post<AuthResponse>('/api/auth/register', {
      email: this.email,
      password: this.password,
      fullName: this.fullName
    }).subscribe({
      next: res => {
        // Store refresh token in localStorage for persistence across page reloads
        localStorage.setItem('refreshToken', res.refreshToken);
        this.store.dispatch(loginSuccess({
          token: res.accessToken,
          email: res.email,
          role: res.role
        }));
        this.router.navigate(['/events']);
      },
      error: err => {
        this.error = err.error?.error || 'Registration failed';
        this.loading = false;
      }
    });
  }
}
