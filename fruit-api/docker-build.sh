#! /bin/bash
# docker 原生指令生成镜像 本地使用
# docker build --force-rm -f src/main/docker/Dockerfile -t bqd/fruit-service ./target
# docker-compose 启动服务
# docker-compose -f docker-compose-local.yml up -d fruit-service
# 直接用docker启动
# docker run --env SPRING_PROFILES_ACTIVE=local --name fruit-service -d -p 18000:18000 bqd/fruit-service -v /Users/surjur/logs/order:/data/logs/order

mvn clean package docker:build -Dmaven.test.skip
docker image prune -f