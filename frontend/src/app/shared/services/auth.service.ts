import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap, catchError } from 'rxjs/operators';
import { AuthRequest, AuthResponse, User } from '../models/auth.model';
import { ApiResponse } from '../models/order.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8000/api/v1/auth';
  private currentUserSubject = new BehaviorSubject<User | null>(this.getUserFromStorage());
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {}

  login(credentials: AuthRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.apiUrl}/login`, credentials)
      .pipe(
        tap(response => {
          if (response.success && response.data) {
            this.storeUser(response.data);
            this.currentUserSubject.next({
              username: response.data.username,
              role: response.data.role,
              token: response.data.token
            });
          }
        }),
        catchError(error => {
          throw error;
        })
      );
  }

  register(credentials: AuthRequest, email: string): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(`${this.apiUrl}/register`, credentials, {
      params: { email }
    }).pipe(
      tap(response => {
        if (response.success && response.data) {
          this.storeUser(response.data);
          this.currentUserSubject.next({
            username: response.data.username,
            role: response.data.role,
            token: response.data.token
          });
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem('currentUser');
    localStorage.removeItem('token');
    this.currentUserSubject.next(null);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  private storeUser(authResponse: AuthResponse): void {
    localStorage.setItem('token', authResponse.token);
    localStorage.setItem('currentUser', JSON.stringify({
      username: authResponse.username,
      role: authResponse.role
    }));
  }

  private getUserFromStorage(): User | null {
    const user = localStorage.getItem('currentUser');
    return user ? JSON.parse(user) : null;
  }
}