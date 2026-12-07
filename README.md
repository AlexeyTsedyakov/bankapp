# bankapp

Микросервисное демо-приложение «Банк» — это приложение с веб-интерфейсом, которое позволяет пользователю (клиенту
банка):

* регистрироваться в системе по логину и паролю (заводить аккаунт);
* добавлять счета в различных валютах;
* класть виртуальные деньги на счёт и снимать их;
* переводить деньги между своими счетами с учётом конвертации в различные валюты;
* переводить деньги на другой счёт с учётом конвертации в различные валюты;
* получать уведомления по email: проверить ящик можно по адресу http://mailpit.localhost:8080 (Mailpit).

Приложение состоит из следующих микросервисов:

* фронта (Front UI);
* сервиса аккаунтов (Accounts);
* сервиса обналичивания денег (Cash);
* сервиса перевода денег между счетами одного или двух аккаунтов (Transfer);
* сервиса конвертации валют (Exchange);
* сервиса генерации курсов валют (Exchange Generator);
* сервиса блокировки подозрительных операций (Blocker);
* сервиса уведомлений (Notifications).

Java, Spring Boot, Spring Web MVC, Spring Security, Spring Data JDBC, Spring Cloud (Gateway, Consul),
Thymeleaf, HTMX, Bulma, Postgres, Flyway, Keycloak, Consul, Mailpit, Docker, Kubernetes, Helm

## Требования

* Java 25+
* Docker, Kubernetes

## Как собирать

1. Создать `.env` файл из шаблона [.env.example](.env.example) в корне проекта. Значения по-умолчанию можно оставить
2. `./gradlew clean build`

## Как запустить с помощью Kubernetes

### Требования

Инструкция рассчитана на встроенный кластер `kubeadm` в **Docker Desktop**. Также должны быть установлены:

- `kubectl`
- `helm`

### Шаги запуска

1. [Собрать приложение](#сборка-проекта).

2. Собрать Docker-образы:

   ```bash
   ./gradlew jibDockerBuild
   ```

3. Подготовить кластер Kubernetes:

   ```bash
   # Создать секрет из файла .env
   kubectl create secret generic bankapp-secrets --from-env-file=.env

   # Установить контроллер Gateway API (NGINX Gateway Fabric)
   kubectl kustomize "https://github.com/nginx/nginx-gateway-fabric/config/crd/gateway-api/standard?ref=v2.9.1" | kubectl apply -f -
   helm upgrade --install ngf oci://ghcr.io/nginx/charts/nginx-gateway-fabric \
     -n nginx-gateway --create-namespace
   kubectl wait --timeout=5m -n nginx-gateway deployment/ngf-nginx-gateway-fabric --for=condition=Available
   ```

4. Установить Helm-релиз приложения:

   ```bash
   helm upgrade --install bankapp ./helm/bankapp
   ```

5. Перейти на: http://localhost:8080

## Как тестировать

1. `./gradlew test`