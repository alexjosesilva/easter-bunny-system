import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { AuthRequest, AuthResponse, UserRole } from '../models/auth.model';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [AuthService]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should login successfully', () => {
    const credentials: AuthRequest = {
      username: 'testuser',
      password: 'password123'
    };

    const mockResponse: AuthResponse = {
      token: 'jwt-token-123',
      username: 'testuser',
      role: UserRole.USER,
      expiresIn: 86400000
    };

    service.login(credentials).subscribe(response => {
      expect(response.success).toBe(true);
      expect(response.data?.token).toBe('jwt-token-123');
      expect(localStorage.getItem('token')).toBe('jwt-token-123');
    });

    const req = httpMock.expectOne('http://localhost:8000/api/v1/auth/login');
    expect(req.request.method).toBe('POST');
    req.flush({ success: true, data: mockResponse });
  });

  it('should logout and clear localStorage', () => {
    localStorage.setItem('token', 'test-token');
    localStorage.setItem('currentUser', JSON.stringify({ username: 'test' }));

    service.logout();

    expect(localStorage.getItem('token')).toBeNull();
    expect(localStorage.getItem('currentUser')).toBeNull();
  });

  it('should return token from localStorage', () => {
    const testToken = 'test-jwt-token';
    localStorage.setItem('token', testToken);

    const token = service.getToken();

    expect(token).toBe(testToken);
  });

  it('should return true if authenticated', () => {
    localStorage.setItem('token', 'test-token');

    expect(service.isAuthenticated()).toBe(true);
  });

  it('should return false if not authenticated', () => {
    localStorage.removeItem('token');

    expect(service.isAuthenticated()).toBe(false);
  });
});