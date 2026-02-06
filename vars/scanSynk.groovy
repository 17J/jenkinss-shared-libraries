// vars/scanSnyk.groovy
def call(String dirPath, String projectName) {
    dir(dirPath) {
        withCredentials([string(credentialsId: 'snyk-cred', variable: 'SNYK_TOKEN')]) {
            sh '''
                snyk auth $SNYK_TOKEN
                snyk test --severity-threshold=high --json-file-output=snyk-${projectName}.json || true
            '''
        }
    }
}