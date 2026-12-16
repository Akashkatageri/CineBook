FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY src ./src
COPY web ./web
RUN mkdir -p out && javac -encoding UTF-8 -d out src/com/cinebook/model/*.java src/com/cinebook/*.java
CMD ["java", "-cp", "out", "com.cinebook.Main"]
