# avenirs-portfolio-platform

Settings and contents of Avenirs-ESR ePortfolio: everything an administrator configures which is
neither a user nor an institution. These belong to
[avenirs-portfolio-back-office](https://github.com/avenirs-esr/avenirs-portfolio-back-office), the
directory.

| Module | Content | Endpoints |
| --- | --- | --- |
| `tool` | National, regional and local tools, with their banner | `/back-office/tools/**` |
| `cgu` | Versions of the terms of use | `/back-office/cgu/**` |
| `websitecontent` | Alert, "build my life project" page | `/back-office/config/website-content/**` |
| `additionalskill` | Levels of the additional skills | `/back-office/config/additional-skills/**` |
| `trace` | Rules applied to the traces | `/back-office/config/traces` |
| `configuration` | Key/value store shared by the last three | |
| `file` | Files of the tools and of the terms of use | `/back-office/files`, `/back-office/storage/**` |
| `directory` | Calls to the back-office | |

The endpoints keep the paths they had in the back-office, from which this service was extracted in
December 2026: the fronts did not have to change. See
[the article](https://avenirs-esr.github.io/dev-doc/platform-service/).

## Link with the back-office

A local tool belongs to an institution. The service stores the id of the institution only, and asks
the back-office for the rest: name, type, institutions of a learner, of a staff member, of an
administrator. The port is `tool/domain/port/output/InstitutionDirectory`, implemented by
`directory/infrastructure/adapter/client/HttpInstitutionDirectory`.

- Without the back-office, the endpoints of the local tools and of the tools available to a learner
  fail, as well as the uploads (the author of a file is a user). The others work.
- A tool whose institution was deleted is no longer returned.
- The back-office never calls this service.

## Data

One PostgreSQL database, `avenirs_platform`, whose tables are created by Liquibase at startup
(`SPRING_LIQUIBASE_ENABLED=true`). The default configurations are added at each startup when missing
(`ReferenceData`), in every environment. There is no demo data.

## Environment variables

| Variable | Use |
| --- | --- |
| `DB_PASSWORD` | Password of the database |
| `AUTHENTICATION_API_KEY` | Key expected from the other services |
| `BACK_OFFICE_API_KEY` | Key sent to the back-office |
| `security.hmac.secret` | Signature of the security context, shared with the gateway |

[srv-dev](https://github.com/avenirs-esr/srv-dev) runs the service with the others.

## Build

`avenirs-portfolio-common` comes from GitHub Packages, which requires a token even to read. Once per
machine, create a GitHub token (classic) with the `read:packages` scope only, and declare it in
`~/.m2/settings.xml` for the server `github`:

```xml
<settings>
  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_LOGIN</username>
      <password>YOUR_TOKEN</password>
    </server>
  </servers>
</settings>
```

```bash
./mvnw verify     # Docker required: the tests run on PostgreSQL 17 (Testcontainers)
```

The build takes the latest release of common. To test a branch of common:
`./mvnw verify -Davenirs-common.version=<branch>-SNAPSHOT`.
