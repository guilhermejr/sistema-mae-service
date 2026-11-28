# mae-service

Microserviço dos registros diários de saúde da mãe da Camila: pressão arterial, frequência cardíaca, temperatura e oxigenação de manhã, tarde e noite, mais diurese, dejeções e observações. Atende a aba **Mãe** do frontend.

| | |
|---|---|
| Porta | `9014` |
| Context path | `/mae-service` |
| Perfil | `ROLE_MAE` |

## Endpoints

| Método | Caminho | O que faz |
|---|---|---|
| `GET` | `/registros?ano=2026&mes=11` | Os dias do mês, do primeiro ao último. |
| `POST` | `/registros` | Lança um dia (não pode repetir nem ser no futuro). |
| `GET` / `PUT` / `DELETE` | `/registros/{aaaa-mm-dd}` | Um dia. |

Os dados não são de um usuário: quem tem `ROLE_MAE` vê e edita os mesmos dias.

## Rodando

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
./mvnw clean package
VAULT_TOKEN=<token> java -jar target/mae-service-*.jar --spring.profiles.active=dev
```

Precisa de `secret/mae-service` no Vault e de `mae-service/mae-service.yml` no repositório de configuração. Detalhes em `CLAUDE.md`.
