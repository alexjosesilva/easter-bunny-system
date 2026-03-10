import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { OrderService } from './order.service';
import { AuthService } from './auth.service';
import { BehaviorLevel, DeliveryPreference, Order, OrderStatus } from '../models/order.model';

describe('OrderService', () => {
  let service: OrderService;
  let httpMock: HttpTestingController;
  let authService: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [OrderService, AuthService]
    });
    service = TestBed.inject(OrderService);
    authService = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);

    spyOn(authService, 'getToken').and.returnValue('test-token-123');
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should create an order', () => {
    const mockOrder: Order = {
      childName: 'João',
      childAge: 8,
      city: 'São Paulo',
      state: 'SP',
      wishList: ['Boneca'],
      behaviorLevel: BehaviorLevel.EXCELLENT,
      deliveryPreference: DeliveryPreference.BASKET
    };

    service.createOrder(mockOrder).subscribe(response => {
      expect(response.success).toBe(true);
      expect(response.data?.childName).toBe('João');
    });

    const req = httpMock.expectOne('http://localhost:8000/api/v1/orders');
    expect(req.request.method).toBe('POST');
    expect(req.request.headers.get('Authorization')).toBe('Bearer test-token-123');
    req.flush({ success: true, data: mockOrder });
  });

  it('should get order by id', () => {
    const mockOrder: Order = {
      id: '1',
      childName: 'Maria',
      childAge: 7,
      city: 'Rio de Janeiro',
      state: 'RJ',
      wishList: ['Livro'],
      behaviorLevel: BehaviorLevel.GOOD,
      deliveryPreference: DeliveryPreference.CHOCOLATE,
      status: OrderStatus.APPROVED
    };

    service.getOrder('1').subscribe(response => {
      expect(response.data?.id).toBe('1');
    });

    const req = httpMock.expectOne('http://localhost:8000/api/v1/orders/1');
    expect(req.request.method).toBe('GET');
    req.flush({ success: true, data: mockOrder });
  });

  it('should get orders by status', () => {
    service.getOrdersByStatus(OrderStatus.PENDING).subscribe(response => {
      expect(response.success).toBe(true);
    });

    const req = httpMock.expectOne('http://localhost:8000/api/v1/orders/status/PENDING');
    expect(req.request.method).toBe('GET');
    req.flush({ success: true, data: [] });
  });
});