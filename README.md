# Sistema Cliente-Servidor com Replicacao e Eleicao de Lider

Projeto Spring Boot em Java com replicacao de dados em arquivos texto, detecao de falhas e eleicao automatica de servidor primario via gateway.

## Arquitetura

Cliente -> Gateway -> Primaria -> Replica1 e Replica2

## Estrutura de Pastas

- clientApp
- gateway-service
- server_principal
- server_replica
- server_replica2

## Portas

- Gateway: 8085
- Primaria: 8080
- Replica1: 8081
- Replica2: 8082

## Endpoints (servidores)

- POST /save (recebe do gateway)
- POST /replicate (recebe replicacao do primario)
- POST /sync (sincroniza dados completos)
- GET /data (retorna todos os usuarios)
- GET /health (retorna status e role)
- POST /role/primary (promove a primario)
- POST /role/replica (rebaixa a replica)

## Endpoints (gateway)

- POST /save (encaminha para o primario ativo)
- GET /health (informa quem e o primario atual)

## Persistencia

Cada servidor grava dados em arquivo .txt:

- Primaria: database.txt
- Replica1: database-replica.txt
- Replica2: database-replica2.txt

## Como executar

Em cada pasta, rode o Spring Boot com Maven Wrapper:

1. Primaria
   - cd server_principal
   - .\mvnw spring-boot:run

2. Replica1
   - cd server_replica
   - .\mvnw spring-boot:run

3. Replica2
   - cd server_replica2
   - .\mvnw spring-boot:run

4. Gateway
   - cd gateway-service
   - .\mvnw spring-boot:run

5. Cliente (envia um usuario de exemplo)
   - cd clientApp
   - .\mvnw spring-boot:run

## Testes sugeridos

1. Sistema normal
   - Suba todos os servicos
   - Rode o cliente
   - Verifique os arquivos .txt nas pastas dos servidores

2. Failover
   - Derrube a primario (CTRL+C no server_principal)
   - Rode o cliente novamente
   - Verifique que uma replica virou primario e o sistema continuou

3. Retorno da primario antiga
   - Suba novamente o server_principal
   - Ele sincroniza dados com a primario atual e volta como replica

## Observacoes

- A eleicao e por prioridade: primario -> replica1 -> replica2.
- O gateway decide e promove automaticamente o novo primario.
- O gateway sincroniza qualquer servidor que voltar (incluindo a primario antiga) a partir do primario atual.
- O primario atual nao e trocado quando a primario antiga volta.
