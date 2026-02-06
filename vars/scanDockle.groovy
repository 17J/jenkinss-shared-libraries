// vars/scanDockle.groovy
def call(String image = "", String failOnError = false) {
    if (image == "") {
        error "Image name required for Dockle scan! e.g. scanDockle('myregistry/myapp:latest')"
    }
    
    echo "Running Dockle scan on image: ${image}"
    
    script {
        def exitCode = sh(script: "dockle --exit-code 0 --format json ${image} > dockle-report.json || echo \$?", returnStdout: true).trim()
        
        if (exitCode != "0" && failOnError.toBoolean()) {
            error "Dockle found issues in ${image}! Check report."
        } else if (exitCode != "0") {
            echo "⚠️ Dockle found issues (non-fatal) - see dockle-report.json"
        } else {
            echo "✅ Dockle scan passed for ${image}"
        }
        
        archiveArtifacts artifacts: 'dockle-report.json', allowEmptyArchive: true
    }
}

