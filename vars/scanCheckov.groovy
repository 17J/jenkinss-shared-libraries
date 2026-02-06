// vars/scanCheckov.groovy
def call(Map config = [:]) {
    def directory   = config.directory ?: '.'
    def outputFormat = config.outputFormat ?: 'cli,junitxml'
    def outputPath  = config.outputPath ?: 'checkov-results'
    def softFail    = config.softFail ?: true
    
    echo "Running Checkov IaC scan on ${directory}"
    
    sh """
        mkdir -p ${outputPath}
        checkov -d ${directory} \
            --output ${outputFormat} \
            --output-file-path console,${outputPath}/results.xml \
            ${softFail ? '--soft-fail' : ''} \
            || true
    """
    
    junit testResults: "${outputPath}/results.xml", allowEmptyResults: true
}