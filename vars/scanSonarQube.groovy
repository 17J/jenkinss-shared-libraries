// vars/scanSonarQube.groovy
def call(Map config = [:]) {
    def serverName = config.serverName ?: 'sonar'  // Sonar server config name in Jenkins
    def scannerHome = tool 'sonar-scanner'  // Global tool
    
    echo "Running SonarQube analysis..."
    
    withSonarQubeEnv(serverName) {
        sh """
            ${scannerHome}/bin/sonar-scanner \
            -Dsonar.projectKey=${config.projectKey ?: env.JOB_NAME} \
            -Dsonar.sources=. \
            -Dsonar.exclusions=**/node_modules/**,**/target/** \
            ${config.extraParams ?: ''}
        """
    }
}