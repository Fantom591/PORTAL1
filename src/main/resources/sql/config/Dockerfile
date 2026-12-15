FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -B compile dependency:copy-dependencies -DincludeScope=runtime

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/classes classes
COPY --from=build /app/target/dependency lib
CMD ["bash", "-c", "until (echo > /dev/tcp/localhost/5432) 2>/dev/null; do sleep 1; done; exec java -cp 'classes:lib/*' com.mipt.portal1.Main"]
