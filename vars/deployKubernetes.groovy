// vars/deployKubernetes.groovy
def call(String namespace, List<String> manifests) {
    withKubeConfig(/* your params copy from original */) {
        manifests.each { file ->
            sh "kubectl apply -f ${file} -n ${namespace}"
        }
        sh "sleep 60s"  // can make configurable
    }
}