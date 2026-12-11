# Marketplace Distribuído com Mensageria (RabbitMQ)

Aplicação web de marketplace com múltiplos vendedores e checkout unificado, demonstrando arquitetura distribuída com **comunicação assíncrona via RabbitMQ**, **Worker independente**, **persistência com Docker Volumes**, **controle seguro de estoque**, **estornos simulados (integrais e parciais)** e **arquitetura MVC**.

---

## 1. Arquitetura do Sistema

O projeto executa **5 containers Docker** independentes orquestrados via `docker-compose.yml`:

```mermaid
flowchart LR
    User["Navegador (Cliente / Vendedor)"] --> Frontend["Frontend\n(Nginx + HTML/CSS/JS/Bootstrap)\nPorta 3000"]
    Frontend -->|"HTTP / JSON (JWT)"| Backend["Backend API\n(Java 21 + Spring Boot MVC)\nPorta 8080"]
    Backend --> MySQL[("MySQL 8.0\n(Volume mysql_data)\nPorta 3306")]
    Backend --> Uploads[("Imagens Locais\n(Volume uploads_data)")]
    Backend -->|"Mensagens Persistentes\n(pós-commit)"| RabbitMQ["RabbitMQ 3.13\n(Volume rabbitmq_data)\nPortas 5672 / 15672"]
    RabbitMQ -->|"ACK Manual + Retry + DLQ"| Worker["Worker\n(Serviço Java/Spring Independente)"]
    Worker --> MySQL
```

### Estrutura de Diretórios

- `backend/` — API REST em arquitetura MVC (`controller`, `service`, `repository`, `entity`, `dto`, `security`, `messaging`, `config`).
- `worker/` — Serviço Java/Spring Boot independente responsável exclusivamente por consumir mensagens do RabbitMQ e processar pedidos de forma assíncrona e idempotente.
- `frontend/` — Interface web separada (HTML, CSS, JavaScript puro, Bootstrap 5, Bootstrap Icons e SweetAlert2) servida via Nginx.
- `docker-compose.yml` — Orquestração dos 5 serviços e dos volumes persistentes (`mysql_data`, `uploads_data`, `rabbitmq_data`).

---

## 2. Como Executar

Pré-requisito: **Docker Desktop** (ou Docker Engine + Docker Compose) em execução.

Na raiz do projeto, execute:

```bash
docker compose up -d --build
```

### URLs de Acesso

| Serviço | URL / Endereço | Credenciais / Observações |
|---|---|---|
| **Frontend (Aplicação Web)** | http://localhost:3000 | Interface de Cliente e Vendedor |
| **Backend API** | http://localhost:8080/api/health | API REST JSON + `/uploads/**` |
| **RabbitMQ Management** | http://localhost:15672 | Usuário: `user` / Senha: `123` (configurável via `.env`, veja `.env.example`) |
| **MySQL** | `localhost:3306` | Banco: `marketplace` / Usuário: `marketplace` / Senha: `marketplace` |

### Contas de Demonstração Pré-Cadastradas (`backend/src/main/resources/data.sql`)

Ao iniciar a aplicação com o banco limpo, o arquivo `backend/src/main/resources/data.sql` popula automaticamente 8 categorias, 11 contas (todas com senha **`123456`**), 8 lojas especializadas, endereços e 61 produtos variados distribuídos por todas as categorias:

| Tipo | Nome | E-mail | Senha | Loja |
|---|---|---|---|---|
| **Cliente** | Cliente Padrão | `cliente@email.com` | `123456` | — |
| **Cliente** | Ana Cliente | `clienteana@email.com` | `123456` | — |
| **Cliente** | Bruno Comprador | `clientebruno@email.com` | `123456` | — |
| **Vendedor** | Carlos Tech | `vendedortech@email.com` | `123456` | Tech Store Alpha |
| **Vendedor** | Daniela Estilo | `vendedorestilo@email.com` | `123456` | Casa & Estilo Beta |
| **Vendedor** | Eduardo Outlet | `vendedoroutlet@email.com` | `123456` | Outlet Express Gama |
| **Vendedor** | Beatriz Livros | `vendedorlivraria@email.com` | `123456` | Livraria Alexandria & Mangás |
| **Vendedor** | Gabriel Sports | `vendedoresportes@email.com` | `123456` | Arena Esportes & Aventura |
| **Vendedor** | Helena Moda | `vendedormoda@email.com` | `123456` | Ateliê Urbano Moda |
| **Vendedor** | Igor Games | `vendedorgames@email.com` | `123456` | Pixel & Tabuleiro Games |
| **Vendedor** | Juliana Café & Casa | `vendedorcasa@email.com` | `123456` | Empório Café & Lar |

> **Atalho para teste de estorno parcial (R\$ 250):** adicione ao carrinho `Mouse Gamer RGB` (R\$ 100 — Loja Alpha) + `Luminária de Mesa LED` (R\$ 80 — Loja Beta) + `Cabo USB-C Reforçado [FALHA]` (R\$ 70 — Loja Gama). Ao aprovar o pagamento, os dois primeiros serão confirmados e o terceiro passará pelos 3 retries, cairá na `orders.dlq`, devolverá o estoque e fará estorno parcial de R\$ 70 (valor líquido R\$ 180).

### Comandos Úteis

```bash
# Ver status dos containers
docker compose ps

# Acompanhar logs do Worker em tempo real
docker compose logs -f worker

# Parar containers mantendo banco, imagens e filas (persistência por volumes)
docker compose down

# Subir novamente mantendo os dados
docker compose up -d

# Resetar completamente o ambiente (apaga volumes e começa com banco limpo)
docker compose down -v && docker compose up -d
```

---

## 3. Topologia de Mensageria e Resiliência (RabbitMQ)

A comunicação entre **Backend** e **Worker** ocorre exclusivamente por mensageria (sem chamadas HTTP para processar pedidos):

- **Exchange principal (`orders.exchange`, Direct, durável)** -> roteia `order.process` para **`orders.process.queue`** (durável).
- **Fila de retry (`orders.retry.queue`, durável)** -> configurada com `x-message-ttl = 3000ms` e dead-letter de volta para `orders.exchange` (`order.process`).
- **Dead Letter Queue (`orders.dlq`, durável)** -> vinculada à `orders.dlx` (`order.dlq`), recebe mensagens após esgotar as **3 tentativas de retry**.
- **Publicação pós-commit**: o Backend só envia mensagens ao RabbitMQ após confirmar o commit da transação no MySQL, evitando condições de corrida.
- **Mensagens persistentes** (`DeliveryMode.PERSISTENT`) e **ACK manual** (`AcknowledgeMode.MANUAL`): nenhuma mensagem é removida da fila antes do processamento bem-sucedido no banco.
- **Idempotência**: o Worker verifica o status do pedido sob lock pessimista (`FOR UPDATE`) antes de confirmar ou compensar, evitando processamento, devolução de estoque ou estorno duplicados.
