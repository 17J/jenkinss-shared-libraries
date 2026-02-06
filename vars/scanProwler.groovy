// vars/scanProwler.groovy
def call(Map config = [:]) {
    def region      = config.region ?: 'us-east-1'
    def outputDir   = config.outputDir ?: 'prowler-reports'
    def checksGroup = config.checksGroup ?: 'all'
    
    echo "Running Prowler AWS security scan..."
    
    sh """
        mkdir -p ${outputDir}
        prowler aws --output-format json csv html \
            --output-directory ${outputDir} \
            --region ${region} \
            -g ${checksGroup} || true
    """
    
    archiveArtifacts "${outputDir}/**/*"
    echo "Prowler reports archived - check ${outputDir}"
}