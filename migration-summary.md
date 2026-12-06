# Karta -> Quarkus Migration Summary

- **Origen:** Spring Boot 3.2.1 · Java 21 · Maven (rama `main`)
- **Destino:** Quarkus 3.40.2 LTS · Java 21 · Maven (rama `quarkus-migration`)
- **Estrategia:** full-quarkus (APIs nativas, sin extensiones `quarkus-spring-*`) · Modelo reactivo: none
- **Fecha:** 2026-12-04

## 1. Resumen ejecutivo
Backend migrado al 100 % a APIs nativas de Quarkus (JAX-RS/Quarkus REST, CDI, Panache, SmallRye JWT). Compila, 9/9 tests `@QuarkusTest` pasan y el jar arranca contra PostgreSQL. No quedan `TODO: Migration required` ni imports `org.springframework`. El contrato HTTP (rutas, formato `ResponseDto`, códigos 401/403/400) se mantiene, así que el frontend no requiere cambios.

## 2. Módulos
| Módulo | Estado |
|---|---|
| prerequisite, planning, build, persistence, service, rest, testing, cleanup | Completo |
| messaging, frontend | Omitido (no aplica) |

## 3. Componentes
- Entidades JPA (11): sin cambios salvo `User` (ya no implementa `UserDetails`).
- Repositorios (9): `JpaRepository` -> `PanacheRepositoryBase<T, UUID>` con los mismos nombres de método.
- Servicios (12): `@ApplicationScoped` + `@Transactional` (jakarta) a nivel de clase en los que escriben.
- Controllers (11): recursos JAX-RS; `ResponseEntity<T>` -> `T` / `Response`.
- Seguridad: `SecurityConfig`/`JwtAuthenticationFilter`/`UserDetailsServiceImpl` -> `@Authenticated`/`@RolesAllowed`/`@PermitAll` + SmallRye JWT.

## 4. Mapeo tecnológico
- spring-boot-starter-web -> quarkus-rest + quarkus-rest-jackson
- spring-boot-starter-data-jpa -> quarkus-hibernate-orm-panache + quarkus-jdbc-postgresql
- spring-boot-starter-security + jjwt -> quarkus-smallrye-jwt (+ -build) + quarkus-elytron-security-common (BCrypt)
- spring-boot-starter-validation -> quarkus-hibernate-validator
- springdoc-openapi -> quarkus-smallrye-openapi (mismas rutas `/swagger-ui`, `/v3/api-docs`)
- actuator + micrometer-prometheus -> quarkus-smallrye-health + quarkus-micrometer-registry-prometheus (mismas rutas `/actuator/health`, `/actuator/prometheus`)
- spring-dotenv -> soporte nativo de `.env` en Quarkus
- `SseEmitter` -> `SseEventSink` · `MultipartFile` -> `@RestForm FileUpload` · `@RestControllerAdvice` -> `@ServerExceptionMapper`
- `RequestContextHolder`/`SecurityContextHolder` -> `CurrentVertxRequest` / `SecurityIdentity`

## 5. Build y despliegue
```bash
./mvnw quarkus:dev              # dev (Dev Services levanta PostgreSQL en Docker)
./mvnw test                     # tests
./mvnw clean package            # target/quarkus-app/quarkus-run.jar
java -jar target/quarkus-app/quarkus-run.jar
docker compose up --build       # Dockerfile actualizado al layout fast-jar
```

## 6. Base de datos
`quarkus.datasource.*` solo con prefijo `%prod.` (en prod se sobrescribe con `QUARKUS_DATASOURCE_JDBC_URL/USERNAME/PASSWORD`). Se usa `CamelCaseToUnderscoresNamingStrategy` para mantener el esquema snake_case de Spring (verificado: `password_hash`, `reset_code_expires_at`, …). `schema-management.strategy=update` equivale a `ddl-auto=update`.

## 7. Cambios de comportamiento a tener en cuenta
1. **Los tokens emitidos por la versión Spring dejan de valer**: los nuevos llevan `iss=karta` y `groups`, así que los usuarios tienen que volver a iniciar sesión una vez. Los hashes BCrypt existentes siguen funcionando (cubierto por un test).
2. **Transacciones**: antes cada `save()` era su propia transacción; ahora todo el método de servicio es atómico. Si un método falla a mitad, se deshace todo lo que ya había escrito.
3. **Login con usuario inactivo**: devuelve 401 "Invalid credentials" (antes daba un 500 por `DisabledException`).
4. **`quarkus:dev` ya no usa tu PostgreSQL local** `localhost:5432/karta_db`, sino un contenedor efímero. Para usar el local, define `%dev.quarkus.datasource.*`.
5. **Tag `application`** de Micrometer (`management.metrics.tags.application`) eliminado; Prometheus ya añade `application=karta` en el scrape.
6. CORS se mantiene igual que en Spring (cualquier origen y con credenciales). Quarkus avisa de que es inseguro; se recomienda limitarlo con `quarkus.http.cors.origins`.

## 8. Informes
Sin informes de validadores externos (`quarkit_validate` MCP no disponible: se omitió la validación automática de persistencia).

## 9. Próximos pasos
- Restringir CORS a los orígenes reales (`cors.allowed-origins` sigue en properties y no se usa, igual que en Spring).
- Probar el chat SSE con una `GEMINI_API_KEY` real desde el frontend.
- Cambiar `DataInitializer` (comentado) por un `@Observes StartupEvent` si se quiere el usuario admin por defecto (ya está reescrito dentro del comentario).

## 10. Patrones clave
- `PanacheRepositoryBase` conservando las firmas `findByX` -> los servicios casi no cambian (`findById` -> `findByIdOptional`, `save` -> `persist`, `findAll` -> `listAll`).
- `SecurityIdentity` inyectado en los recursos con el nombre `authentication` -> las llamadas a servicios quedan iguales.
- `JWTAuthContextInfo` producido con `@Alternative` para verificar HS256 con un secreto en crudo (por configuración, SmallRye solo acepta claves PEM/JWK).
- `SecurityIdentityAugmentor` que rechaza los refresh tokens usados como Bearer.

## 11. Lecciones
- `smallrye.jwt.verify.secretkey` no acepta un secreto en texto plano, y el dev-service de smallrye-jwt genera un par RSA si no hay clave PEM/JWK configurada.
- Una propiedad String vacía (`${GEMINI_API_KEY:}`) cuenta como ausente en Quarkus -> se cambió a `Optional<String>`.

## 12. Recursos
- https://quarkus.io/guides/security-jwt · https://quarkus.io/guides/hibernate-orm-panache · https://quarkus.io/guides/rest

## 13. Conclusión
Migración completa y verificada (6/6 checks). Pendiente: revisión manual de CORS y prueba de extremo a extremo con el frontend.

---
_Generado por Devin — skill migrate-spring-to-quarkus_
