FROM eclipse-temurin:25-jdk-noble AS builder
WORKDIR /builder

COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw dependency:go-offline --batch-mode

COPY src src
RUN ./mvnw package -DskipTests --batch-mode
RUN java -Djarmode=tools -jar target/searchsystem.jar extract --destination extracted

FROM eclipse-temurin:25-jre-noble
WORKDIR /app

COPY --from=builder /builder/extracted/lib/ ./lib/
COPY --from=builder /builder/extracted/searchsystem.jar ./

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "searchsystem.jar"]