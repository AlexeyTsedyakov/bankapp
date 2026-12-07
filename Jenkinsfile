pipeline {
    agent any

    environment {
        KUBECONFIG = credentials('kubeconfig')
    }

    stages {
        stage('prepare') {
            steps {
                sh "chmod +x gradlew"
            }
        }

        stage('test') {
            steps {
                sh './gradlew clean test'
            }
            post {
                always {
                    junit '**/build/test-results/test/*.xml'
                }
            }
        }

        stage('build images') {
            steps {
                sh 'docker image inspect eclipse-temurin:25-jre-alpine >/dev/null 2>&1 || docker pull eclipse-temurin:25-jre-alpine'
                sh './gradlew jibDockerBuild'
            }
        }
        stage('prepare cluster') {
            steps {
                withCredentials([file(credentialsId: 'bankapp-env', variable: 'ENV_FILE')]) {
                    sh 'kubectl create secret generic bankapp-secrets --from-env-file="$ENV_FILE" --dry-run=client -o yaml | kubectl apply -f -'
                }

                sh 'kubectl kustomize "https://github.com/nginx/nginx-gateway-fabric/config/crd/gateway-api/standard?ref=v2.9.1" | kubectl apply -f -'
                sh 'helm upgrade --install ngf oci://ghcr.io/nginx/charts/nginx-gateway-fabric -n nginx-gateway --create-namespace'
                sh 'kubectl wait --timeout=5m -n nginx-gateway deployment/ngf-nginx-gateway-fabric --for=condition=Available'
            }
        }

        stage('deploy helm chart') {
            steps {
                sh 'helm upgrade --install bankapp ./helm/bankapp'
                sh 'kubectl rollout restart deployment -l app.kubernetes.io/instance=bankapp'
            }
        }
    }
}