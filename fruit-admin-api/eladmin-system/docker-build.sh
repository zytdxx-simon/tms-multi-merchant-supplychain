#! /bin/bash
# docker 原生指令生成镜像 本地使用
# docker build --force-rm -f src/main/docker/Dockerfile -t bqd/fruit-admin-service ./target
# docker-compose 启动服务
# docker-compose -f docker-compose-local.yml up -d fruit-admin-service
# 直接用docker启动
# docker run --env SPRING_PROFILES_ACTIVE=local --name fruit-admin-service -d -p 18001:18001 bqd/fruit-admin-service -v /Users/surjur/logs/fruit-admin-service:/data/logs/fruit-admin-service

# mvn clean package docker:build -Dmaven.test.skip
docker build --force-rm --no-cache -t bqd/fruit-admin-service .
docker image prune -f