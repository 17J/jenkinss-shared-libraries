// vars/scanGitleaks.groovy
def call(Map config = [:]) {
    def repoUrl = config.repoUrl ?: env.GIT_URL
    def failOnLeak = config.failOnLeak ?: true
    
    echo "Running Gitleaks secret scan..."
    
    script {
        def status = sh(script: """
            gitleaks detect --source=. --redact --report-format json --report-path gitleaks-report.json || echo \$?
        """, returnStdout: true).trim()
        
        if (status != "0" && failOnLeak) {
            error "Gitleaks found secrets! Check gitleaks-report.json"
        } else if (status != "0") {
            echo "⚠️ Secrets detected (non-fatal)"
        } else {
            echo "✅ No secrets found"
        }
        
        archiveArtifacts 'gitleaks-report.json'
    }
}