// vars/artifactNexusDeploy.groovy
def call(Map config = [:]) {
    def settingsFileId = config.settingsFileId ?: 'nexus-settings'  // Config File Provider ID
    def goals          = config.goals ?: 'clean deploy'
    def pomFile        = config.pomFile ?: 'pom.xml'
    
    echo "Deploying artifact to Nexus using ${goals}"
    
    configFileProvider([configFile(fileId: settingsFileId, variable: 'MAVEN_SETTINGS')]) {
        sh "mvn -s \$MAVEN_SETTINGS ${goals} -f ${pomFile}"
    }
}