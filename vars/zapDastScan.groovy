// vars/zapDastScan.groovy
def call(String targetUrl) {
    sh """
        docker pull ghcr.io/zaproxy/zaproxy:stable || true
        docker run --rm -v \$(pwd):/zap/wrk/:rw -t ghcr.io/zaproxy/zaproxy:stable \
            zap-baseline.py -t ${targetUrl} -r zap-report.html -I || echo "ZAP done"
    """
    archiveArtifacts 'zap-report.html'
}