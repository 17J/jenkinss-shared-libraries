// vars/scanOWASPDependencyCheck.groovy
def call(Map config = [:]) {
    def installation = config.odcInstallation ?: 'owasp'  // Global tool name in Jenkins
    def extraArgs     = config.additionalArguments ?: '--format ALL --prettyPrint'
    def scanPath      = config.scanPath ?: '.'
    def failOnHigh    = config.failOnHigh ?: false
    
    echo "Running OWASP Dependency-Check on ${scanPath}"
    
    dependencyCheck odcInstallation: installation,
                     additionalArguments: "${extraArgs} -s ${scanPath}"
    
    dependencyCheckPublisher pattern: '**/dependency-check-report.xml'
    
    if (failOnHigh) {
        // You can add custom logic or use plugin's built-in thresholds
        echo "High severity failures will be checked in post-build if configured"
    }
}