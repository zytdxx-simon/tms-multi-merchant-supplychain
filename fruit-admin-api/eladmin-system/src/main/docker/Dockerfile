FROM java:8

ENV SPRING_PROFILES_ACTIVE=dev

WORKDIR /data/www/java/fruit-admin-service

EXPOSE 18001

ADD fruit-admin-service.jar ./fruit-admin-service.jar

ENTRYPOINT ["java", "-jar", "fruit-admin-service.jar"]

CMD ["--logging.config=classpath:logback-${SPRING_PROFILES_ACTIVE}.xml"]
