// vars/scanTerrascan.groovy
def call(Map config = [:]) {
    def directory     = config.directory ?: '.'                // IaC folder to scan
    def iacType       = config.iacType ?: 'terraform'         // terraform, k8s, helm, docker, etc.
    def format        = config.format ?: 'json'                // json, sarif, yaml, etc.
    def outputFile    = config.outputFile ?: 'terrascan-report.json'
    def failOnHigh    = config.failOnHigh ?: false             // Fail pipeline if HIGH/CRITICAL violations
    def softFail      = config.softFail ?: true                // If true, don't hard fail even on issues
    def extraArgs     = config.extraArgs ?: ''                 // e.g., '--severity HIGH,CRITICAL'

    echo "Running Terrascan IaC scan on ${directory} (type: ${iacType})"

    script {
        // Run Terrascan (assume terrascan binary available in agent or use docker run)
        def scanCmd = """
            terrascan scan \
                -d ${directory} \
                -i ${iacType} \
                -t ${format} \
                -o ${outputFile} \
                ${extraArgs} \
                || echo \$?
        """

        def exitCode = sh(script: scanCmd, returnStdout: true).trim()

        // Archive report
        archiveArtifacts artifacts: outputFile, allowEmptyArchive: true

        if (exitCode != "0") {
            if (softFail) {
                echo "⚠️ Terrascan found violations (soft fail mode) - check ${outputFile}"
            } else if (failOnHigh) {
                // You can parse JSON for severity if needed, but simple exit code handling
                error "Terrascan found issues! Pipeline failing. See archived report."
            } else {
                error "Terrascan scan failed with exit code ${exitCode}"
            }
        } else {
            echo "✅ Terrascan scan passed - no violations found"
        }
    }
}