# ParkPass API

API de estacionamento em Kotlin e Spring Boot. Tickets e pagamentos ficam em `mutableListOf`, no processo da aplicação. O CRUD de clientes do ClientHub continua disponível.

## Executar e testar

```powershell
./gradlew.bat bootRun
./gradlew.bat test
```

A API inicia em `http://localhost:8081`. Os dados em memória são perdidos quando a aplicação reinicia e não são compartilhados entre instâncias.

## Frontend

O frontend React 19 + TypeScript fica em `frontend/` e usa Vite, Tailwind CSS 4 e uma camada tipada em `src/services/parkingApi.ts`.

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Abra `http://localhost:5173`. Durante o desenvolvimento, o Vite encaminha `/api` para `http://localhost:8081`. Em produção, o navegador usa o caminho relativo `/api`, roteado pelo Vercel para o backend. `VITE_API_URL` é opcional para substituir esse comportamento. Pix e cartão chamam o endpoint de demonstração do backend, sem integração com um provedor financeiro.

## Endpoints ParkPass

### Check-in

`POST /api/v1/tickets/check-in`

```json
{"plate":"BRA2E19","location":"Estacionamento Central"}
```

### Orçamento

`GET /api/v1/tickets/{código-ou-placa}/quote`

### Pagamento

`POST /api/v1/tickets/{código-ou-placa}/pay`

```json
{"method":"PIX"}
```

Métodos: `PIX`, `CARD` e `FREE`. `FREE` só é aceito com saldo zero.

### Validação da saída

`POST /api/v1/tickets/{código-ou-placa}/validate-exit`

Exemplo PowerShell:

```powershell
$ticket = Invoke-RestMethod -Method Post -Uri 'http://localhost:8081/api/v1/tickets/check-in' -ContentType 'application/json' -Body '{"plate":"BRA2E19","location":"Estacionamento Central"}'
Invoke-RestMethod -Method Get -Uri "http://localhost:8081/api/v1/tickets/$($ticket.identifier)/quote"
Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/v1/tickets/$($ticket.identifier)/pay" -ContentType 'application/json' -Body '{"method":"PIX"}'
Invoke-RestMethod -Method Post -Uri "http://localhost:8081/api/v1/tickets/$($ticket.identifier)/validate-exit"
```

## Decisões de design

- `BigDecimal` evita os erros de precisão binária de tipos como `Double` em dinheiro.
- Enums restringem status e formas de pagamento aos valores válidos.
- Os repositórios usam `mutableListOf` para manter o projeto simples e sem banco; métodos sincronizados protegem as operações básicas das listas entre requisições.
- Os services concentram as regras, enquanto controllers traduzem HTTP para chamadas de serviço e DTOs limitam os dados de entrada e saída.
- Bean Validation rejeita placas e campos inválidos antes de executar a regra de negócio.

## Tarifa

O cálculo cobra R$ 3 por fração iniciada de 30 minutos. Assim, 60 minutos custam R$ 6 e 102 minutos custam R$ 12. O escopo original mencionava R$ 18 para 102 minutos, valor divergente da regra descrita; foi implementada a regra de R$ 12.

## Deploy no Vercel com Services

O arquivo `vercel.json` define dois serviços no mesmo projeto: Vite serve o frontend a partir de `frontend/`, e o backend usa o runtime container com `Dockerfile.vercel`. O rewrite `/api/(.*)` aparece antes do rewrite catch-all, então as rotas da API chegam ao Spring Boot mantendo o prefixo `/api`.

1. Envie o repositório ao Git e importe-o no Vercel com a raiz do projeto em `clienthubapi/`.
2. Selecione o framework preset **Services** nas configurações do projeto, caso a detecção não o selecione automaticamente.
3. Faça o deploy conectado ao Git ou, pela CLI, rode `vercel link` e `vercel deploy --prod` na raiz do `clienthubapi`.
4. Confira a URL pública. As páginas vão para o frontend; as requisições `/api/*` vão para o backend.

O container lê `PORT` e, se a variável não existir, usa a porta 80. Localmente, sem `PORT`, o Spring Boot continua na porta 8081. Ele escuta em `0.0.0.0`. O CORS fica configurado para `http://localhost:5173` no desenvolvimento; frontend e backend no mesmo domínio não precisam dessa permissão em produção.

No Vercel, serviços sem tráfego escalam para zero (a documentação informa cerca de cinco minutos em produção e 30 segundos em preview). Como os tickets e pagamentos vivem somente em memória, ao encerrar ou substituir uma instância esses dados desaparecem; instâncias simultâneas também mantêm listas separadas. Para dados duráveis e compartilhados, conecte um banco de dados gerenciado e migre os repositórios para persistência.
