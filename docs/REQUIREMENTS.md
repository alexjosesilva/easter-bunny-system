# 🐰 Requisitos do Sistema - Easter Bunny Orders

## 1. Visão Geral

Sistema de gerenciamento de pedidos de Páscoa com autenticação, priorização inteligente e processamento assíncrono. 
Desenvolvido em **Java 17** com **Spring Boot 3.2** + **WebFlux** e **Angular 16+**.

---

## 2. REQUISITOS FUNCIONAIS

### 2.1 Cadastro de Pedidos (RF-001)

**Descrição:** O sistema deve permitir o registro completo de um pedido.

**Campos obrigatórios:**
- ✅ ID do pedido (auto-gerado)
- ✅ Nome da criança
- ✅ Idade da criança
- ✅ Nome do responsável
- ✅ Cidade
- ✅ Estado/UF
- ✅ Lista de itens desejados (1-5 itens)
- ✅ Categoria do pedido:
  - `CHOCOLATE`
  - `BRINQUEDO`
  - `CESTA`
  - `SURPRESA`
- ✅ Nível de comportamento:
  - `EXCELENTE` (score: 100)
  - `BOM` (score: 75)
  - `REGULAR` (score: 50)
  - `TRAVESSO` (score: 25)
- ✅ Data do pedido (auto-preenchida)
- ✅ Status inicial: `RECEBIDO`

**Atores:** RESPONSÁVEL, ADMIN

**Precondição:** Usuário autenticado com role RESPONSÁVEL ou ADMIN

**Fluxo principal:**
1. Usuário clica em "Novo Pedido"
2. Preenche formulário reativo (validações em tempo real)
3. Clica em "Enviar"
4. Sistema valida regras de negócio
5. Se válido, persiste no banco e retorna ID
6. Se inválido, retorna lista de erros

**Fluxo alternativo:** Validação falha → Feedback visual com erros específicos

**Resultado esperado:** 
```json
{
  "success": true,
  "data": {
    "id": "order-uuid",
    "status": "RECEBIDO",
    "createdAt": "2026-03-10T10:30:00Z"
  }
}