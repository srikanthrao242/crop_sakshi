FROM eclipse-temurin:17-jre

WORKDIR /app

COPY SMSService/target/scala-2.13/SMSService.jar /app/SMSService.jar

EXPOSE 9000

ENV JAVA_OPTS="-Xms256m -Xmx768m"

ENTRYPOINT ["sh", "-lc", "exec java ${JAVA_OPTS:--Xms256m -Xmx768m} -Dconfig.override_with_env_vars=true -jar /app/SMSService.jar"]
