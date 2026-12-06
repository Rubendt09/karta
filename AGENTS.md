# Karta (backend Quarkus)

- Build: `./mvnw clean package -DskipTests` (artefacto: `target/quarkus-app/quarkus-run.jar`)
- Compilar: `./mvnw clean compile -DskipTests`
- Tests: `./mvnw test` (requiere Docker: Dev Services levanta PostgreSQL)
- Dev: `./mvnw quarkus:dev` (lee `.env`; necesita `JWT_SECRET`, opcional `GEMINI_API_KEY`)
- Stack: Quarkus 3.40.2, Quarkus REST, Hibernate ORM Panache (repositorios), SmallRye JWT HS256, PostgreSQL.
- Frontend React/Vite en `frontend/` (independiente).
