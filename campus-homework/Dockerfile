FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --chmod=0444 target/campus-homework-system-1.0.0.jar /app/service.jar
USER 10001
ENV SPRING_PROFILES_ACTIVE=demo SERVER_ADDRESS=0.0.0.0 FILE_UPLOAD_DIR=/tmp/course-files
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/service.jar"]
