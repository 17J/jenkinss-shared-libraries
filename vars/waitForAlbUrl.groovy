// vars/waitForAlbUrl.groovy
def call(String ingressName, String namespace, int timeoutMin = 5) {
    timeout(time: timeoutMin, unit: 'MINUTES') {
        waitUntil {
            def alb = sh(script: "kubectl get ingress ${ingressName} -n ${namespace} -o jsonpath='{.status.loadBalancer.ingress[0].hostname}' || echo ''", returnStdout: true).trim()
            if (alb) {
                env.K8S_URL = alb
                echo "ALB ready: http://${alb}"
                return true
            }
            echo "Waiting for ALB..."
            sleep 20
            return false
        }
    }
}