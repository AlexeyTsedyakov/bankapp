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
Thymeleaf, HTMX, Bulma, Postgres, Flyway, Keycloak, Consul, Mailpit, Docker, Kubernetes, Helm, Jenkins

## Требования

* Java 25+
* Docker, Kubernetes

## Как собирать

1. Создать `.env` файл из шаблона [.env.example](.env.example) в корне проекта. Значения по-умолчанию можно оставить
2. `./gradlew clean build`

## Как запустить с помощью Kubernetes

Инструкция рассчитана на встроенный кластер `kubeadm` в **Docker Desktop**. 
Также должны быть установлены: `kubectl`, `helm`

1. [Собрать приложение](#как-собирать).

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
   helm install ngf oci://ghcr.io/nginx/charts/nginx-gateway-fabric --create-namespace -n nginx-gateway
   kubectl wait --timeout=5m -n nginx-gateway deployment/ngf-nginx-gateway-fabric --for=condition=Available
   ```

4. Установить Helm-релиз приложения:

   ```bash
   helm upgrade --install bankapp ./helm/bankapp
   ```

5. Перейти на: http://localhost:8080

## Как запустить с помощью Jenkins

1. Поднять контейнер Jenkins:

   ```bash
   docker compose -f jenkins/docker-compose.yaml up -d --build
   ```

2. Открыть http://localhost:8081, получить пароль первого входа и пройти мастер настройки (*Install suggested plugins*):

   ```bash
   docker exec bankapp-jenkins cat /var/jenkins_home/secrets/initialAdminPassword
   ```

3. Подготовить копию `~/.kube/config` для доступа из контейнера — в блоке `clusters` заменить:
   * `server` на `https://host.docker.internal:6443`;
   * `certificate-authority-data` на `insecure-skip-tls-verify: true`.

4. Добавить два секрета (*Manage Jenkins → Credentials → Global → Add Credentials*, тип **Secret file**):
   * `kubeconfig` — подготовленная копия `~/.kube/config`;
   * `bankapp-env` — файл `.env` из корня проекта.

5. Создать джобу типа **Pipeline** (*Pipeline script from SCM → Git*): указать URL репозитория, ветку `*/master` и путь к скрипту `Jenkinsfile`.

6. Запустить сборку (**Build Now**). После завершения перейти на http://localhost:8080.

## Как тестировать

1. `./gradlew test`