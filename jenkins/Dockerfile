FROM jenkins/jenkins:lts-jdk25

USER root

# Docker CLI
COPY --from=docker:cli /usr/local/bin/docker /usr/local/bin/docker

# kubectl
RUN set -eux; \
    ARCH=$(dpkg --print-architecture); \
    KUBECTL_VERSION=$(curl -fsSL https://dl.k8s.io/release/stable.txt); \
    curl -fsSL "https://dl.k8s.io/release/${KUBECTL_VERSION}/bin/linux/${ARCH}/kubectl" -o /usr/local/bin/kubectl; \
    chmod +x /usr/local/bin/kubectl;

# helm
RUN curl -fsSL https://raw.githubusercontent.com/helm/helm/main/scripts/get-helm-3 | bash

USER jenkins
