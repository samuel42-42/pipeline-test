FROM eclipse-temurin:25-jre
COPY target/pipeline-test-0.0.1-SNAPSHOT.jar /app/app.jar
ENTRYPOINT [ "java","-jar","/app/app.jar" ]
