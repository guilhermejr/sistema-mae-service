# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

Daily health records of Camila's mother, for the frontend's "Mãe" tab: blood pressure, heart rate, temperature and oxygen saturation in the morning, afternoon and night, plus diuresis, bowel movements (*dejeções*) and free-text notes. Camila enters the whole day at once, at night.

| | |
|---|---|
| Port | `9014` |
| Context path | `/mae-service` |
| Role required | `ROLE_MAE` |

Part of a personal microservices system; sibling repos live at `../sistema-*`. The API gateway fronts it at `https://sistema-backend.guilhermejr.net/mae-service`.

## API

- `GET /registros?ano&mes` — the month's days, oldest first. A missing day is just absent.
- `GET|PUT|DELETE /registros/{yyyy-MM-dd}` — one day. `PUT` replaces every field; the date itself never changes (it's the key).
- `POST /registros` — a new day. Refused (400) when the day already exists or is after today **in Bahia time** (`RelogioConfig`: at 22h the UTC date is already tomorrow).

Each shift travels as `{ pa, fc, temperatura, oxigenacao }`; responses always carry the three shifts, with nulls when not measured. A day with nothing at all filled is refused.

## The data model

- One table, `registros`, keyed by `data`. The shifts are an `@Embeddable` (`Medicao`) mapped three times with `@AttributeOverride`; Hibernate reads an all-null shift as `null`, and `RegistroService.medicao` does the same on write.
- **Not per user.** There is no `usuario` column: everyone with `ROLE_MAE` (Camila and Guilherme, `V007` in autenticacao-service) sees and edits the same days.
- `pa` is text as typed, `"13/8"` (cmHg, as the caregivers write it). New values must match `\d{1,3}/\d{1,3}`; old ones were imported as they were.
- `diurese` is the day's count as the caregiver notes it (3 or 4 in the old data), not volume. `dejecoes` is yes/no/null; "fez pouco" stays in the notes, as it always did.

`V002__Dados.sql` is the old MySQL table `saude_registros` (58 days, 01/10–27/11/2026), copied as it was; its header lists the odd values left for Camila to check (`"15/"`, temperatures like 35,02).

## Database

PostgreSQL with Flyway. `spring-boot-flyway` must stay in `pom.xml` (Spring Boot 4 keeps the Flyway auto-configuration there; with only `flyway-core` nothing is applied).

The Hikari pool is **3** (`mae-service.yml` in the config repo): ten services with the default 10 already filled the local PostgreSQL's `max_connections` of 100, and this service gets one write a day.

## Security and configuration

JWT validation comes from `net.guilhermejr.sistema:seguranca-jwt` (auto-configuration; `@PreAuthorize` depends on it).

- **Vault** — `secret/application` (shared) and `secret/mae-service` (`eurekaHostname`, `maeDBHost`, `maeDBBase`, `maeDBUser`, `maeDBPass`)
- **Config Server** — `mae-service/mae-service.yml`: port, context path, datasource, pool size

`VAULT_TOKEN` is required and has no default.

## Building and running

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./mvnw clean package
VAULT_TOKEN=<token> java -jar target/mae-service-*.jar --spring.profiles.active=dev
```

Before `mae-service.yml` is pushed to the config repo, add `--spring.config.additional-location=file:../repositorio-cofiguracao-sistema-prd/mae-service/mae-service.yml`.

`./mvnw test` runs `RegistroServiceTest` (no Spring context, repository mocked).

## Deploying

`git push origin main` **is** the deploy, through the VPS `post-receive` hook, like the sibling services. The `Dockerfile` only copies a prebuilt jar and has a `HEALTHCHECK` on `/actuator/health`.
