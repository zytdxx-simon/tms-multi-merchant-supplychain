FROM java:8

ENV SPRING_PROFILES_ACTIVE=test

WORKDIR /data/www/java/fruit-service

EXPOSE 18000

ADD fruit-service.jar ./fruit-service.jar

ENTRYPOINT ["java", "-jar", "fruit-service.jar"]

CMD ["--spring.config.location=classpath:${SPRING_PROFILES_ACTIVE}/", "--logging.config=classpath:${SPRING_PROFILES_ACTIVE}/logback.xml"]
