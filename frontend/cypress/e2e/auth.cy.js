describe('Authentication Flow', () => {
  beforeEach(() => {
    cy.visit('http://localhost:4200');
  });

  it('should display login page', () => {
    cy.contains('Sistema de Pedidos do Coelho da Páscoa').should('be.visible');
    cy.get('input[formControlName="username"]').should('exist');
    cy.get('input[formControlName="password"]').should('exist');
    cy.get('button[type="submit"]').should('be.visible');
  });

  it('should show validation error when submitting empty form', () => {
    cy.get('button[type="submit"]').should('be.disabled');
  });

  it('should login successfully with valid credentials', () => {
    cy.get('input[formControlName="username"]').type('admin');
    cy.get('input[formControlName="password"]').type('admin123');
    cy.get('button[type="submit"]').click();

    cy.url().should('include', '/dashboard');
    cy.window().then((win) => {
      expect(win.localStorage.getItem('token')).to.exist;
    });
  });

  it('should display error message on invalid credentials', () => {
    cy.get('input[formControlName="username"]').type('invalid');
    cy.get('input[formControlName="password"]').type('wrongpass');
    cy.get('button[type="submit"]').click();

    cy.contains('Erro ao fazer login').should('be.visible');
  });

  it('should logout successfully', () => {
    // Login first
    cy.get('input[formControlName="username"]').type('admin');
    cy.get('input[formControlName="password"]').type('admin123');
    cy.get('button[type="submit"]').click();
    
    cy.url().should('include', '/dashboard');

    // Logout
    cy.get('[data-testid="logout-btn"]').click();
    cy.url().should('include', '/auth/login');
  });
});