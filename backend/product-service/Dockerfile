FROM --platform=$BUILDPLATFORM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY auth-service/pom.xml auth-service/
COPY product-service/pom.xml product-service/
COPY gateway-service/pom.xml gateway-service/
COPY product-service/src product-service/src
RUN mvn -pl product-service -am clean package -DskipTests

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=builder /build/product-service/target/product-service-1.0.0.jar app.jar
EXPOSE 8082
ENV JAVA_OPTS="-Xms128m -Xmx256m"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
