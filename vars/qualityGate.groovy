// vars/qualityGate.groovy
def call(Map config = [:]) {
    def timeoutMin = config.timeout ?: 10
    def abortOnFail = config.abortPipeline ?: true
    
    echo "Waiting for SonarQube Quality Gate..."
    
    timeout(time: timeoutMin, unit: 'MINUTES') {
        def qg = waitForQualityGate()
        if (qg.status != 'OK' && abortOnFail) {
            error "Quality Gate failed: ${qg.status}"
        } else if (qg.status != 'OK') {
            echo "⚠️ Quality Gate warning: ${qg.status}"
        } else {
            echo "✅ Quality Gate passed!"
        }
    }
}