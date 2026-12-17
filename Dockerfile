# ---------- Giai đoạn 1: build file jar bằng Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml trước rồi tải dependency. Docker cache bước này,
# nên lần build sau chỉ sửa code Java thì không phải tải lại thư viện.
COPY pom.xml .
RUN mvn -q -B dependency:go-offline

# Copy source và build, bỏ qua test (test chạy riêng bằng mvn test)
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---------- Giai đoạn 2: chỉ chạy, dùng image JRE nhỏ gọn ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Không chạy app bằng root
RUN useradd --system --uid 1001 appuser
USER appuser

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
