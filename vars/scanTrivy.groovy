// vars/scanTrivy.groovy
def call(Map config = [:]) {
    def target        = config.target ?: error("Target required! e.g. 'myimage:latest' or 'fs:/path'")
    def scanType      = config.scanType ?: 'image'            // image, fs, repo, etc.
    def severity      = config.severity ?: 'HIGH,CRITICAL'    // comma-separated
    def exitCode      = config.exitCode ?: 0                  // 0 = warn only, 1 = fail on found vulns
    def outputFormat  = config.outputFormat ?: 'table'        // table, json, sarif
    def outputFile    = config.outputFile ?: 'trivy-report.json'
    def ignoreUnfixed = config.ignoreUnfixed ?: true
    def timeout       = config.timeout ?: '10m'
    def noProgress    = config.noProgress ?: true

    echo "Running Trivy scan on ${target} (${scanType}) - severity: ${severity}"

    script {
        def trivyCmd = """
            trivy ${scanType} \
                --exit-code ${exitCode} \
                --severity ${severity} \
                --format ${outputFormat} \
                --output ${outputFile} \
                ${ignoreUnfixed ? '--ignore-unfixed' : ''} \
                ${noProgress ? '--no-progress' : ''} \
                --timeout ${timeout} \
                ${target}
        """

        // If using Docker run for Trivy (common in agents without Trivy installed)
        // def trivyCmd = "docker run --rm -v /var/run/docker.sock:/var/run/docker.sock aquasec/trivy:latest ${scanType} ..."

        def status = sh(script: trivyCmd + " || echo \$?", returnStdout: true).trim()

        archiveArtifacts artifacts: outputFile, allowEmptyArchive: true

        if (status != "0" && exitCode.toInteger() == 1) {
            error "Trivy found vulnerabilities (${severity})! Pipeline failing. Check ${outputFile}"
        } else if (status != "0") {
            echo "⚠️ Trivy detected issues (non-fatal) - review report"
        } else {
            echo "✅ Trivy scan passed - no critical/high vulnerabilities"
        }
    }
}