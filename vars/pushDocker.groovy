// vars/pushDocker.groovy
def call(String imageName) {
    withCredentials([usernamePassword(credentialsId: 'docker-cred', usernameVariable: 'DOCKER_USERNAME', passwordVariable: 'DOCKER_PASSWORD')]) {
        sh "docker login -u ${DOCKER_USERNAME} -p ${DOCKER_PASSWORD}"
        sh "docker push ${env.DOCKER_REGISTRY}/${imageName}:latest"
    }
}