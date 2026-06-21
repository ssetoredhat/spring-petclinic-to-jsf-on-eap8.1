# JSF PetClinic on JBoss EAP 8.1

This is a migration of the Spring PetClinic application to JSF (Jakarta Faces) running on JBoss EAP 8.1 as a bootable JAR.

Work with Claude Code.

## Technology Stack

- **Java**: 21
- **Jakarta EE**: 10
- **JSF**: 4.0 (Jakarta Faces)
- **JPA**: 3.1 (Jakarta Persistence)
- **CDI**: 4.0 (Jakarta Contexts and Dependency Injection)
- **JAX-RS**: 3.1 (Jakarta RESTful Web Services)
- **PrimeFaces**: 14.0 (Jakarta version)
- **JBoss EAP**: 8.1 Update 6.1
- **eap-maven-plugin**: 2.0.1.Final-redhat-00016
- **Channel Version**: 1.6.1.GA-redhat-00003
- **Database**: H2 (default), MySQL, PostgreSQL

## Building the Application

### Prerequisites

- JDK 21 or later
- Maven 3.8 or later
- Red Hat Maven repository access (for JBoss EAP dependencies)

### Build Standard WAR

```bash
mvn clean package
```

The WAR file will be created in `target/jsf-petclinic.war`

### Build JBoss EAP 8.1 Bootable JAR

```bash
mvn clean package -Pbootable-jar -DskipTests
```

The bootable JAR will be created in `target/jsf-petclinic-bootable.jar`

**Note**: 
- Building the bootable JAR requires access to Red Hat Maven repositories. If you encounter authentication errors, you may need to configure your Maven settings with Red Hat credentials.
- The build creates a server structure in `target/server/` directory
- First build may take longer due to dependency downloads

## Running the Application

### Run Bootable JAR

```bash
java -jar target/jsf-petclinic-bootable.jar
```

**Startup Time**: Approximately 8-9 seconds

### Deploy WAR to JBoss EAP 8.1

Copy the WAR file to your JBoss EAP deployments directory:

```bash
cp target/jsf-petclinic.war $JBOSS_HOME/standalone/deployments/
```

Or use the server structure created by eap-maven-plugin:

```bash
cd target/server
bin/standalone.bat  # Windows
# or
bin/standalone.sh   # Linux/Mac
```

### Access the Application

- **URL**: http://localhost:8080/petclinic/
- **Context Path**: /petclinic
- **Management Console**: http://127.0.0.1:9990/management (disabled by default)

## Features

- **Owner Management**: Create, update, search owners with HTTP GET-based search
- **Pet Management**: Add/edit pets for owners with PrimeFaces DatePicker
- **Visit Management**: Schedule visits for pets
- **Veterinarian Listing**: View all veterinarians with their specialties
- **Internationalization**: Support for 9 languages (en, de, es, fa, ko, pt, ru, tr, ja)
- **REST API**: JSON/XML endpoint at `/api/vets`
- **Validation**: Bean Validation integration with JSF
- **Pagination**: PrimeFaces DataTable with AJAX-based pagination (5 items per page)
- **Search with URL Parameters**: Bookmarkable search results with query parameters
- **Responsive UI**: Bootstrap 5 styling with custom PetClinic theme

## Database

The application uses H2 in-memory database by default. The database is automatically initialized on startup with schema and sample data via the `DatabaseInitializer` CDI bean using the CDI Observer pattern (`@Observes @Initialized(ApplicationScoped.class)`).

**Sample Data**:
- 10 Owners with pets
- 6 Pet Types (cat, dog, lizard, snake, bird, hamster)
- 5 Veterinarians with specialties
- Multiple visits

## Architecture

- **Presentation Layer**: JSF Facelets (XHTML) with PrimeFaces components
- **Business Layer**: CDI beans (@Named with @ViewScoped/@RequestScoped)
  - `@RequestScoped`: Stateless operations (search forms, navigation)
  - `@ViewScoped`: Stateful operations (list display with pagination)
- **Service Layer**: CDI beans with @Transactional
- **Data Access Layer**: JPA repositories with EntityManager
- **Entity Layer**: JPA entities with Bean Validation
- **Converters**: Custom JSF converters for entity object binding

## Key Technical Decisions

1. **Bean Scoping**: 
   - Search forms use `@RequestScoped` 
   - List pages use `@ViewScoped` for pagination support
   - Search results passed via URL parameters (HTTP GET)

2. **Navigation**:
   - `faces-redirect=true` for GET redirects
   - `f:viewParam` and `f:viewAction` for parameter handling

3. **Date Handling**:
   - PrimeFaces DatePicker with `showIcon="true"` for LocalDate inputs
   - `f:convertDateTime` with `type="localDate"` for display

4. **Entity Converters**:
   - Custom converters retrieve data from @ViewScoped bean
   - Avoids transaction issues in converter execution

5. **Database Initialization**:
   - CDI Observer pattern instead of EJB @Singleton @Startup
   - Executes on `@Initialized(ApplicationScoped.class)` event

## Package Structure

```
dev.megascus.samples.jsf.petclinic
├── model          # Base entity classes
├── owner          # Owner, Pet, Visit entities, repositories, services, beans
├── vet            # Vet, Specialty entities, repositories, services, beans
├── system         # System utilities (database initializer, error bean)
└── web            # Web beans (welcome, locale, REST application)
```

## Migration from Spring Boot

This application was migrated from Spring Boot Petclinic to JSF on JBoss EAP 8.1:

- **Spring MVC** → **JSF 4.0**
- **Thymeleaf** → **Facelets (XHTML)**
- **Spring Data JPA** → **JPA with EntityManager**
- **Spring Boot** → **JBoss EAP 8.1 Bootable JAR**
- **@Controller** → **@Named CDI beans**
- **@Service/@Repository** → **CDI beans with @Transactional**
- **Java 17** → **Java 21**

## Galleon Layers

The bootable JAR uses the following Galleon layers:

- `jsf` - Jakarta Server Faces support
- `jpa` - Jakarta Persistence API
- `datasources-web-server` - Web server with datasource support
- `jaxrs-server` - JAX-RS for REST API
- `h2-driver` - H2 database driver

## Additional Resources

- **Migration Guide**: See `spring-boot-to-jboss-eap-knowhow.md` for detailed migration notes and troubleshooting
- **CLAUDE.md**: Project-specific guidance for Claude Code AI assistant

## Performance

- **Build Time**: ~15-17 seconds (with dependencies cached)
- **Startup Time**: ~8-9 seconds
- **Memory Footprint**: Optimized for bootable JAR deployment

## Known Issues & Solutions

See `spring-boot-to-jboss-eap-knowhow.md` for:
- Maven plugin version compatibility
- CDI vs EJB patterns
- JSF EL expression limitations
- PrimeFaces integration tips
- CSS layout fixes

## License

Apache License 2.0

Copyright 2012-2026 the original author or authors.
