describe('Orders Flow', () => {
  beforeEach(() => {
    cy.visit('http://localhost:4200/auth/login');
    cy.get('input[formControlName="username"]').type('admin');
    cy.get('input[formControlName="password"]').type('admin123');
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
  });

  it('should navigate to create order page', () => {
    cy.visit('http://localhost:4200/orders/create');
    cy.contains('Criar Novo Pedido').should('be.visible');
  });

  it('should create a new order', () => {
    cy.visit('http://localhost:4200/orders/create');

    cy.get('input[formControlName="childName"]').type('Pedro Silva');
    cy.get('input[formControlName="childAge"]').type('9');
    cy.get('input[formControlName="city"]').type('Curitiba');
    cy.get('input[formControlName="state"]').type('PR');
    cy.get('select[formControlName="behaviorLevel"]').select('EXCELLENT');
    cy.get('select[formControlName="deliveryPreference"]').select('BASKET');

    cy.get('button[type="submit"]').click();

    cy.url().should('include', '/orders');
    cy.contains('Pedido criado com sucesso').should('be.visible');
  });

  it('should display list of orders', () => {
    cy.visit('http://localhost:4200/orders');
    cy.contains('Meus Pedidos').should('be.visible');
    cy.get('[data-testid="order-card"]').should('exist');
  });

  it('should filter orders by status', () => {
    cy.visit('http://localhost:4200/orders');
    cy.get('button').contains('APPROVED').click();
    cy.get('[data-testid="status-filter"]').should('have.text', 'APPROVED');
  });
});