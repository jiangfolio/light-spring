JAVA_HOME := /home/jiang/workspace/sdks/jdk-25
export JAVA_HOME
export PATH := $(JAVA_HOME)/bin:$(PATH)
MVN ?= mvn
MYSQL_CONTAINER ?= mysql

.PHONY: help build run-system run-portal run-demo init-sql web-install web-dev portal-web-dev hooks

help:
	@echo "build | run-system | run-portal | run-demo | init-sql | web-install | web-dev | portal-web-dev | hooks"

build:
	$(MVN) -DskipTests package

run-system:
	$(MVN) -pl dev-service/dev-system/dev-system-app -am spring-boot:run

run-portal:
	$(MVN) -pl dev-service/dev-portal/dev-portal-app -am spring-boot:run

run-demo:
	$(MVN) -pl dev-service/demoservice -am spring-boot:run

init-sql:
	docker exec -i $(MYSQL_CONTAINER) mysql -uroot -pinfra123! < deploy/sql/light_spring_init_auto_increment.sql

web-install:
	cd web && pnpm install

web-dev:
	cd web && pnpm --filter admin dev

portal-web-dev:
	cd web && pnpm --filter portal dev

hooks:
	./scripts/install-git-hooks.sh
