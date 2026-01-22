FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copy Maven wrapper and parent pom
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Copy all module pom.xml files for dependency resolution
COPY pharmacy-eureka-server/pom.xml pharmacy-eureka-server/pom.xml
COPY pharmacy-api-gateway/pom.xml pharmacy-api-gateway/pom.xml
COPY pharmacy-service/pom.xml pharmacy-service/pom.xml
COPY data-ingestion-service/pom.xml data-ingestion-service/pom.xml

# Copy source code for this module
COPY pharmacy-service/src pharmacy-service/src

# Build only this module with dependencies
RUN chmod +x ./mvnw && ./mvnw clean package -DskipTests -pl pharmacy-service -am

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring
COPY --from=builder /app/pharmacy-service/target/*.jar app.jar
ENV JAVA_OPTS="-Xms256m -Xmx512m"
EXPOSE 8081
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
