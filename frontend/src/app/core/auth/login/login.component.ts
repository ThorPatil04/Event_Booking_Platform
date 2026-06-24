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
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  email = '';
  password = '';
  error = '';
  loading = false;

  constructor(private http: HttpClient, private store: Store, private router: Router) {}

  submit() {
    this.loading = true;
    this.error = '';

    this.http.post<AuthResponse>('/api/auth/login', {
      email: this.email,
      password: this.password
    }).subscribe({
      next: res => {
        localStorage.setItem('refreshToken', res.refreshToken);
        this.store.dispatch(loginSuccess({
          token: res.accessToken,
          email: res.email,
          role: res.role
        }));
        this.router.navigate(['/events']);
      },
      error: err => {
        this.error = err.error?.error || 'Invalid credentials';
        this.loading = false;
      }
    });
  }
}
