# One image for the whole application: Spring Boot serves the REST API and the built frontend from the
# same origin, so no CORS and no second service are needed. See docs/DEPLOYMENT.md.
#
#   docker build -t init .
#   docker run -p 8080:8080 --env-file .env -e DB_HOST=host.docker.internal init

# ---- 1. Frontend: static files in /app/frontend/dist
FROM node:24-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---- 2. Backend: the executable jar, with the frontend inside it as static resources
FROM eclipse-temurin:21-jdk-alpine AS backend
WORKDIR /app/backend
COPY backend/.mvn/ .mvn/
COPY backend/mvnw backend/pom.xml ./
# a checkout on Windows can turn the wrapper's line endings into CRLF, which sh cannot run
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY backend/src/ src/
COPY --from=frontend /app/frontend/dist/ src/main/resources/static/
# the tests run in CI; the image only packages what CI has verified
RUN ./mvnw -B -q package -DskipTests

# ---- 3. Runtime: a JRE and the jar, run as an unprivileged user
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S init && adduser -S init -G init
USER init
WORKDIR /app
COPY --from=backend /app/backend/target/backend-0.0.1-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
