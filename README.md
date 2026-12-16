# Préstamo y reserva de equipos de laboratorio

Aplicación web para consultar equipos de laboratorio universitario y gestionar
solicitudes desde la reserva hasta la devolución. Proyecto de la Unidad 5 de
**Programación Funcional** (UPSE).

- **Backend:** Java 17, Spring Boot 3, Maven.
- **Frontend:** React 18 + TypeScript (Vite).
- **Datos:** PostgreSQL.
- **Arquitectura:** Hexagonal (`domain`, `application`, `ports`/`adapters`) con
  enfoque **Functional Core / Imperative Shell**.

---- **Integrante:** Joseph Gonzalez


## 1. Arquitectura

La solución separa las reglas de negocio puras de la infraestructura.

```
backend/src/main/java/ec/upse/prestamos/
├── domain/                 NÚCLEO FUNCIONAL (puro, determinista, sin infraestructura)
│   ├── model/              Equipo, Solicitud, Periodo, estados, roles (inmutables)
│   ├── service/            MaquinaEstados, ReglasReserva (funciones puras)
│   └── error/              errores de regla de negocio
├── application/            CASOS DE USO (shell imperativo)
│   ├── port/in/            interfaces de entrada (lo que ofrece la app)
│   ├── port/out/           interfaces de salida (repositorios que necesita)
│   └── service/            orquestan: cargan datos, llaman al núcleo, persisten
├── adapter/
│   ├── in/web/             controladores REST, DTOs, seguridad web, manejo de errores
│   └── out/persistence/    entidades JPA, repositorios Spring Data y adaptadores
└── config/                 seguridad, PasswordEncoder, reloj, carga de datos
```

**Functional Core / Imperative Shell.** Las decisiones (si una transición de
estado es válida, si dos periodos se traslapan, si un solicitante está
bloqueado) se toman en `domain/service` con funciones puras que reciben los
datos ya cargados y no tocan base de datos, HTTP ni transacciones. El
`application/service` es el shell: resuelve la identidad del usuario, carga
datos por los puertos de salida, llama al núcleo y persiste el resultado dentro
de una transacción. No se busca volver puras las clases de Spring.

**Dependencias hacia el dominio.** El dominio no conoce Spring ni JPA. La
aplicación depende de interfaces (`port/out`), y los adaptadores JPA las
implementan. Así la base de datos es un detalle reemplazable.

---

## 2. Reglas de negocio implementadas

- **No traslape.** No se aprueba un periodo que se traslape con otro ya
  aprobado/entregado de la misma unidad. Los periodos contiguos (fin = inicio)
  no se traslapan (intervalo semiabierto `[inicio, fin)`).
- **Transiciones de estado.** `PENDIENTE` → aprobar/rechazar/cancelar;
  `APROBADA` → cancelar (antes de la entrega) o entregar; `ENTREGADA` →
  devolver. Cualquier otra transición produce un error claro (HTTP 409).
- **Préstamo vencido.** Un préstamo entregado, vencido y no devuelto bloquea
  nuevas solicitudes del mismo solicitante.
- **Unidad fuera de servicio.** No se puede reservar ni entregar.

---

## 3. Autenticación y autorización

- Login/logout con **Spring Security** y **sesión server-side** (sin JWT).
- **CSRF** activo para peticiones que cambian estado. El backend deja el token
  en la cookie `XSRF-TOKEN` y lo expone en `GET /api/csrf`; el frontend lo envía
  en la cabecera `X-XSRF-TOKEN` y lo renueva tras login y logout. El backend
  rechaza las mutaciones sin token válido.
- **Contraseñas** almacenadas con un `PasswordEncoder` adaptativo (BCrypt). No
  hay texto plano ni credenciales reales: las cuentas son sintéticas.
- **Perfiles:**
  - `SOLICITANTE`: crea solicitudes; lista, consulta y cancela **solo las
    propias**.
  - `LABORATORISTA`: administra el catálogo, lista todas las solicitudes,
    aprueba/rechaza y registra entrega/devolución.
- El servidor deriva la identidad y el propietario de la solicitud del usuario
  autenticado; **nunca** confía en un `userId` enviado por el cliente.
- **Anónimo → 401. Autenticado sin permiso → 403.**

Fuera de alcance (según la consigna): OAuth2, SSO, MFA, restablecimiento de
contraseña por correo, correo y registro público.

### Cuentas sintéticas de demostración

| Usuario | Contraseña | Perfil         |
|---------|------------|----------------|
| `lab1`  | `Lab12345` | LABORATORISTA  |
| `juan`  | `Juan12345`| SOLICITANTE    |
| `maria` | `Maria12345`| SOLICITANTE   |

Se cargan automáticamente la primera vez que arranca el backend (datos
inventados).

---

## 4. Prerrequisitos

- **Java 17** (o superior) y **Maven 3.9+** — el backend incluye `mvnw`, así que
  Maven puede ser opcional.
- **Node.js 18+** y **npm** — para el frontend.
- **Docker** — para PostgreSQL local y para las pruebas de integración
  (Testcontainers). Las pruebas unitarias y de controladores no necesitan Docker.

---

## 5. Configuración

El backend lee la conexión a PostgreSQL de variables de entorno, con estos
valores por defecto (`backend/src/main/resources/application.yml`):

| Variable      | Valor por defecto                              |
|---------------|------------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/prestamos`   |
| `DB_USER`     | `prestamos`                                     |
| `DB_PASSWORD` | `prestamos`                                     |

La forma más rápida de tener esa base es el `docker-compose.yml` incluido.

---

## 6. Ejecución

### a) Base de datos

```bash
docker compose up -d
```

### b) Backend (puerto 8080)

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

### c) Frontend (puerto 5173)

```bash
cd frontend
npm install
npm run dev
```

Abrir <http://localhost:5173>. El frontend usa un proxy de desarrollo que
reenvía `/api` al backend, por lo que el navegador trabaja en el mismo origen y
las cookies de sesión y CSRF funcionan sin configurar CORS.

---

## 7. Comandos de pruebas

Desde `backend/`:

```bash
# Pruebas unitarias y de componentes (núcleo, casos de uso, controladores).
# No requieren Docker.
./mvnw test

# Todas las pruebas, incluidas las de integración (*IT) con PostgreSQL de
# prueba (Testcontainers). Requieren Docker en ejecución.
./mvnw verify
```

### Qué demuestra cada nivel de pruebas

| Nivel | Clase(s) | Qué prueba | Requiere Docker |
|-------|----------|------------|-----------------|
| Núcleo | `PeriodoTest`, `MaquinaEstadosTest`, `ReglasReservaTest` | Reglas puras, sin framework, mocks ni DB | No |
| Casos de uso | `SolicitudServiceTest`, `CatalogoServiceTest` | Lógica de aplicación con repositorios en memoria (fakes) | No |
| Adaptadores | `SolicitudRepositoryAdapterIT` | Persistencia real contra PostgreSQL de prueba aislado | Sí |
| Web/controladores | `SolicitudControllerTest` | 401 anónimo, 403 por perfil, aislamiento de solicitudes propias (mock-user) | No |
| Seguridad integrada | `SeguridadIntegracionIT` | Login/logout, PasswordEncoder, sesión y CSRF (rechazo/aceptación) | Sí |
| Smoke | `SmokeIT` | `GET /api/health` y ciclo reserva → aprobación → entrega → devolución | Sí |

> Los mocks y fakes no prueban que JPA, el esquema o PostgreSQL persistan
> correctamente; por eso se mantiene el smoke CRUD con PostgreSQL de prueba
> aislado. Los tests web con mock-user tampoco prueban hashing real, login real
> ni persistencia; eso lo cubre la prueba de seguridad integrada.

---

## 8. Endpoints principales

| Método | Ruta | Perfil | Descripción |
|--------|------|--------|-------------|
| POST | `/api/auth/login` | público | Inicia sesión |
| POST | `/api/auth/logout` | autenticado | Cierra sesión |
| GET | `/api/auth/me` | autenticado | Usuario actual |
| GET | `/api/csrf` | público | Token CSRF vigente |
| GET | `/api/health` | público | Estado del servicio |
| GET | `/api/equipos` | autenticado | Lista el catálogo |
| POST | `/api/equipos` | LABORATORISTA | Registra una unidad |
| PATCH | `/api/equipos/{id}/estado` | LABORATORISTA | Dentro/fuera de servicio |
| POST | `/api/solicitudes` | SOLICITANTE | Crea una solicitud |
| GET | `/api/solicitudes/mias` | SOLICITANTE | Lista las propias |
| GET | `/api/solicitudes/mias/{id}` | SOLICITANTE | Consulta una propia |
| POST | `/api/solicitudes/{id}/cancelar` | SOLICITANTE | Cancela una propia |
| GET | `/api/solicitudes` | LABORATORISTA | Lista todas |
| POST | `/api/solicitudes/{id}/aprobar` | LABORATORISTA | Aprueba |
| POST | `/api/solicitudes/{id}/rechazar` | LABORATORISTA | Rechaza |
| POST | `/api/solicitudes/{id}/entregar` | LABORATORISTA | Registra entrega |
| POST | `/api/solicitudes/{id}/devolver` | LABORATORISTA | Registra devolución |

---

## 9. Publicar en GitHub

Desde la raíz del proyecto:

```bash
git init
git add .
git commit -m "Proyecto Prestamo y reserva de equipos - Unidad 5"
git branch -M main
git remote add origin https://github.com/<usuario>/prestamo-reserva-equipos.git
git push -u origin main
```

El `.gitignore` ya excluye `target/`, `node_modules/` y `dist/`.

## 10. Datos

Se usan exclusivamente datos inventados o sintéticos. No se incorporan datos
personales reales ni se versionan secretos o credenciales.
