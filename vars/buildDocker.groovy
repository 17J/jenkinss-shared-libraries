// vars/buildDocker.groovy
def call(String contextDir, String dockerfile, String imageName, String tag) {
    echo "Building Docker image: ${imageName}:${tag} from ${contextDir}"
    sh "docker build -t ${imageName}:${tag} --file ${dockerfile} ${contextDir}"
    sh "docker tag ${imageName}:${tag} ${env.DOCKER_REGISTRY}/${imageName}:latest"
}