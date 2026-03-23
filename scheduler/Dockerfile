# ===== Build Stage =====
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

# 依存キャッシュを効かせるためにpom.xmlのみコピー
COPY pom.xml ./
RUN mvn -B -DskipTests dependency:go-offline

# ソースコードをコピーしてビルド
COPY . .
RUN mvn -B -DskipTests package

# ===== Run Stage =====
FROM eclipse-temurin:17-jre
WORKDIR /app

# target 内に作られる jar ファイルをコピー
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]
