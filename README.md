# Magnum FIPE 🚀

Projeto de exemplo em **Java 17 + Spring Boot 3**, estruturado em **microserviços** (`api-gateway`, `api-worker` e `common`), utilizando **PostgreSQL** como banco de dados e **Apache Kafka** para mensageria.

---

## 📦 Requisitos
- Docker e Docker Compose instalados
- JDK 17+
- Maven 3.9+

---

## ⚡ Quick start (com Makefile)
Na raiz do projeto:

```bash
# Sobe Postgres + Kafka
make up

# (Terminal A) — API Gateway no profile dev (sem JWT)
./mvnw -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=dev

# (Terminal B) — API Worker (dev)
./mvnw -pl api-worker spring-boot:run -Dspring-boot.run.profiles=dev

# Swagger do gateway
# http://localhost:8081/swagger-ui/index.html
```

---

## 🗄️ Banco PostgreSQL (Docker puros — os mesmos usados no Makefile)

### Subir o container do Postgres e persistência
```bash
docker run --name pg-fipe   -e POSTGRES_PASSWORD=postgres   -p 5433:5432   -v pgdata_fipe:/var/lib/postgresql/data   -d postgres:16
```

### Criar usuário e database dentro do container
```bash
docker exec -it pg-fipe psql -U postgres -c "CREATE USER fipe WITH PASSWORD 'fipe';"
docker exec -it pg-fipe psql -U postgres -c "CREATE DATABASE fipe OWNER fipe;"
docker exec -it pg-fipe psql -U postgres -c "GRANT ALL PRIVILEGES ON DATABASE fipe TO fipe;"
```

### Testar conexão do host
```bash
psql -h localhost -p 5433 -U fipe -d fipe
# senha: fipe
```

---

## 📡 Kafka (Docker puros — KRaft, sem ZooKeeper)

Usamos a imagem **bitnami/kafka:3.7** com KRaft. Os comandos abaixo são os mesmos alvos do Makefile.

### Rede para isolar serviços
```bash
docker network create fipe-net 2>/dev/null || true
```

### Subir Kafka (porta 9092)
```bash
docker run -d --name kafka --network fipe-net   -p 9092:9092   -e KAFKA_CFG_NODE_ID=1   -e KAFKA_CFG_PROCESS_ROLES=broker,controller   -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@kafka:9093   -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093   -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092   -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER   -e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT   bitnami/kafka:3.7
```

### Criar tópico (caso ainda não exista)
```bash
docker exec kafka kafka-topics.sh   --bootstrap-server localhost:9092   --create --if-not-exists   --topic fipe.marcas --partitions 1 --replication-factor 1
```

> Obs.: Se preferir **conectar o pg-fipe** na mesma rede, remova e suba assim:
> ```bash
> docker rm -f pg-fipe
> docker run --name pg-fipe --network fipe-net >   -e POSTGRES_PASSWORD=postgres >   -p 5433:5432 >   -v pgdata_fipe:/var/lib/postgresql/data >   -d postgres:16
> ```

---

## 🛠️ Alvos do Makefile (documentação)

> **Dica**: se você não usa Make no seu ambiente, rode os **comandos equivalentes** logo abaixo de cada alvo.

### `make db`
Sobe Postgres e cria usuário/banco.
```make
db:
	docker rm -f pg-fipe 2>/dev/null || true
	docker run --name pg-fipe -e POSTGRES_PASSWORD=postgres -p 5433:5432 -v pgdata_fipe:/var/lib/postgresql/data -d postgres:16
	until docker exec pg-fipe pg_isready -U postgres >/dev/null 2>&1; do sleep 1; done
	docker exec -e PGPASSWORD=postgres pg-fipe psql -U postgres -c "DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname='fipe') THEN CREATE USER fipe WITH PASSWORD 'fipe'; END IF; END $$;"
	docker exec -e PGPASSWORD=postgres pg-fipe psql -U postgres -c "SELECT 'CREATE DATABASE fipe OWNER fipe' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname='fipe')\gexec"
```

### `make kafka`
Sobe Kafka (bitnami/kafka, KRaft) e cria o tópico `fipe.marcas`.
```make
kafka:
	docker network create fipe-net 2>/dev/null || true
	docker rm -f kafka 2>/dev/null || true
	docker run -d --name kafka --network fipe-net -p 9092:9092 	  -e KAFKA_CFG_NODE_ID=1 	  -e KAFKA_CFG_PROCESS_ROLES=broker,controller 	  -e KAFKA_CFG_CONTROLLER_QUORUM_VOTERS=1@kafka:9093 	  -e KAFKA_CFG_LISTENERS=PLAINTEXT://:9092,CONTROLLER://:9093 	  -e KAFKA_CFG_ADVERTISED_LISTENERS=PLAINTEXT://localhost:9092 	  -e KAFKA_CFG_CONTROLLER_LISTENER_NAMES=CONTROLLER 	  -e KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP=CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT 	  bitnami/kafka:3.7
	# cria o tópico (idempotente)
	sleep 3
	docker exec kafka kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic fipe.marcas --partitions 1 --replication-factor 1
```

### `make up`
Sobe **DB + Kafka**.
```make
up: db kafka
	@echo "Infra ok: Postgres (5433) e Kafka (9092)"
```

### `make down`
Derruba **DB + Kafka**.
```make
down:
	docker rm -f pg-fipe kafka 2>/dev/null || true
```

### `make logs-db` / `make logs-kafka`
Acompanha logs.
```make
logs-db:
	docker logs -f pg-fipe

logs-kafka:
	docker logs -f kafka
```

### `make run-dev`
Gateway (profile `dev`).
```make
run-dev:
	./mvnw -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=dev
```

### `make run-worker`
Worker (profile `dev`).
```make
run-worker:
	./mvnw -pl api-worker spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## 🌐 Endpoints principais (Swagger)
- `POST /fipe/carga-inicial?tipo=carros` → publica eventos
- `GET  /fipe/marcas?tipo=carros` → marcas distintas
- `GET  /fipe/modelos?marca=CHEVROLET&tipo=carros` → modelos
- `PUT  /fipe/modelos/{codigoModelo}` → atualiza modelo

Swagger: **http://localhost:8081/swagger-ui/index.html**

---

## 🔧 Troubleshooting
- **Conexão DB**: verifique `jdbc:postgresql://localhost:5433/fipe` (`fipe/fipe`) e `docker logs -f pg-fipe`.
- **Kafka**: confira porta `9092`, tópico `fipe.marcas` e logs `docker logs -f kafka`.
- **403/401 no Swagger**: suba em `dev` (sem JWT) ou configure token no profile de segurança.
- **Cache**: em dev, se o GET não refletir mudanças do PUT, desative:
  ```yaml
  spring:
    cache:
      type: none
  ```

---

## ☕ Build & Testes
```bash
./mvnw clean install -DskipTests
./mvnw test
```

Testes de **caminho feliz** para o controller: `FipeControllerHappyPathTest`.
