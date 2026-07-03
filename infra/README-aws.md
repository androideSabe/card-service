# Infra AWS

Todo se desplegó manual via consola AWS y algunos comandos con el CLI.

## Que se creó

- Repositorio ECR con la imagen del servicio
- Cluster ECS Fargate con 2 tareas corriendo
- ALB apuntando al puerto 8080 de cada tarea
- RDS PostgreSQL 16 instancia db.t3.micro
- Secret en Secrets Manager con la key AES-256 para cifrar el PAN

## Push de la imagen

```bash
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com

docker build -t card-service:local .
docker tag card-service:local <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/card-service:latest
docker push <ACCOUNT_ID>.dkr.ecr.us-east-1.amazonaws.com/card-service:latest
```

## Variables en ECS

```
DB_URL=jdbc:postgresql://<RDS_ENDPOINT>:5432/cardsdb
DB_USERNAME=postgres
DB_PASSWORD=<password>
PAN_SECRET_NAME=cards/pan-encryption-key
AWS_REGION=us-east-1
```