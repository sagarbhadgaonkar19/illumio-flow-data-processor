# Stage 1: Build Java
FROM eclipse-temurin:17-jdk-focal AS java-build
WORKDIR /app
# Copy the renamed folder
COPY processor/ ./processor/
RUN javac processor/FlowDataGenerator.java processor/FlowLogParser.java

# Stage 2: Build Go
FROM golang:1.21-alpine AS go-build
WORKDIR /app
COPY go/main.go .
RUN go build -o illumio-flow-data-processor-go main.go

# Stage 3: Runtime
FROM eclipse-temurin:17-jre-focal
WORKDIR /app
COPY --from=java-build /app/processor/ ./processor/
COPY --from=go-build /app/illumio-flow-data-processor-go .
COPY entrypoint.sh .
# Add permissions
RUN chmod +x ./entrypoint.sh

#ENTRYPOINT ["./entrypoint.sh"]
ENTRYPOINT ["sh", "./entrypoint.sh"]
