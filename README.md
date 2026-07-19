# card-service

CRUD de tarjetas desplegado en AWS para desafío técnico.

---

## Stack

- Java 17 + Spring Boot 3.5.X
- Arquitectura Hexagonal
- PostgreSQL 16 en Amazon RDS
- ECS Fargate con 2 réplicas detrás de un ALB
- Cifrado AES-256-GCM del PAN via AWS Secrets Manager
- Migraciones con Flyway
- Logs en CloudWatch

---

## Arquitectura

![Arquitectura](docs/arquitectura.png)

| Componente | Valor |
|-----------|-------|
| ALB | card-service.androidehub.com |
| Task 1 | 172.31.73.67:8080 |
| Task 2 | 172.31.93.123:8080 |
| RDS | cards-db.c0dkoeckcinj.us-east-1.rds.amazonaws.com |

---

## Cómo correr local

Se necesita Docker y Java 17. Primero genera la key:

```bash
python -c "import os,base64; print(base64.b64encode(os.urandom(32)).decode())"
```

Levanta la BD:

```bash
docker run --name postgres-cards \
  -e POSTGRES_DB=cardsdb \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 -d postgres:16-alpine
```

Corre la app (PowerShell):

```powershell
$env:ENCRYPTION_KEY="tu_key_aqui"
$env:DB_URL="jdbc:postgresql://localhost:5432/cardsdb"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
./mvnw spring-boot:run
```

---

## Endpoints

**Crear tarjeta**
```bash
curl -X POST https://card-service.androidehub.com/cards \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -d '{"pan":"4532015112830366","expirationMonth":12,"expirationYear":2027,"cardholderName":"Juan Perez"}'
```

**Obtener por ID**
```bash
curl https://card-service.androidehub.com/cards/{id}
```

**Listar con paginación**
```bash
curl "https://card-service.androidehub.com/cards?limit=10"
curl "https://card-service.androidehub.com/cards?limit=10&cursor={id}"
```

**Buscar por últimos 4**
```bash
curl "https://card-service.androidehub.com/cards/search?last4=0366"
```

**Health**
```bash
curl https://card-service.androidehub.com/health
```

---

## Seguridad

El PAN nunca se guarda en claro. Se cifra con AES-256-GCM antes de persistir — cada cifrado usa un IV aleatorio así que el mismo PAN produce ciphertexts distintos. La clave vive en Secrets Manager. En BD solo queda el `last4` para búsquedas.

El header `Idempotency-Key` evita duplicados en caso de reintentos.

El tráfico hacia el ALB va cifrado en tránsito vía HTTPS (TLS), con certificado emitido por AWS Certificate Manager sobre un dominio propio (`card-service.androidehub.com`).

---

## Evidencia de balanceo

![Balanceo](docs/balanceo-powershell.png)

![CloudWatch](docs/cloudwatch-alb.png)

---

## PANs para probar

- Visa: `4532015112830366`
- Mastercard: `5425233430109903`