# DevSecOps Shared Library for Jenkins Pipelines

This shared library provides reusable Groovy steps for secure, standardized CI/CD pipelines in Jenkins. It includes DevSecOps-focused functions for scanning (secrets, vulnerabilities, IaC, containers), building, pushing artifacts/images, deploying to Kubernetes, and more.

Functions included:

- `artifactNexusDeploy()`
- `buildDocker()`
- `deployKubernetes()`
- `pushDocker()`
- `qualityGate()`
- `scanCheckov()`
- `scanDockle()`
- `scanGitleaks()`
- `scanOWASPDependencyCheck()`
- `scanProwler()`
- `scanSonarQube()`
- `scanSnyk()`
- `scanTerrascan()`
- `scanTrivy()`
- `scanTruffleHog()`
- `waitForAlbUrl()`
- `zapDastScan()`

## Setup & Configuration in Jenkins

To use this shared library in your Jenkins pipelines:

1. **Push this repo to Git**  
   Create a Git repository (GitHub, GitLab, Bitbucket, etc.) and push this shared library code (with `vars/` folder containing all `.groovy` files).

2. **Configure Global Pipeline Library in Jenkins**
   - Go to **Manage Jenkins** → **Configure System** (or **System Configuration** → **Configure System**).
   - Scroll down to **Global Pipeline Libraries** section.
   - Click **Add** to create a new library entry.
   - Fill in the details:
     - **Name**: `devsecops-shared` (or any name you like – this is what you'll use in `@Library` annotation)
     - **Default version**: `main` (or `master`, branch name, tag like `v1.0`, or `*` for latest)
     - **Retrieval method**: Modern SCM → Git (or your SCM)
     - **Project Repository**: `https://github.com/17J/DevSecOps-Three-Tier-Todo-Application-Pipeline.git`
     - **Credentials**: Add if private repo (username/password or SSH key)
     - **Load implicitly**: Leave unchecked (recommended – explicit `@Library` is safer)
     - **Allow default version to be overridden**: Checked (for flexibility)
   - Click **Save**.

3. **Use in Jenkinsfile**  
   At the top of your `Jenkinsfile`:
   ```groovy
   @Library('devsecops-shared') _
   ```

Or with specific version:

```groovy
@Library('devsecops-shared@v1.0') _
```

Now call any function like `scanTrivy(...)`.

**Tip**: For production, use tagged versions (`@v1.2`) to avoid breaking changes.

## Prerequisites & Required Setup

Before using these functions, ensure the following are configured in Jenkins:

### Jenkins Plugins (Install via Manage Jenkins → Manage Plugins)

- Pipeline (workflow-aggregator) – Core for declarative pipelines
- Docker Pipeline – For `docker.build`, `docker.push`, etc.
- Kubernetes – For `withKubeConfig` and kubectl commands
- SonarQube Scanner – For SonarQube integration
- Dependency-Check – For OWASP Dependency-Check publishing
- Config File Provider – For Maven settings.xml (Nexus deploy)
- Credentials Binding – For secrets (Docker, AWS, Sonar, Snyk, etc.)
- HTML Publisher (optional) – To publish custom scan reports
- Blue Ocean (recommended) – Better pipeline visualization

### Global Tools (Manage Jenkins → Global Tool Configuration)

- JDK (e.g., jdk-17)
- Maven (e.g., maven-3.9)
- NodeJS (if frontend scans)
- SonarQube Scanner (name: `sonar-scanner`)
- Dependency-Check (name: `owasp`)

### Required Tools on Jenkins Agents (Install via Docker or package manager)

- `trivy`, `terrascan`, `checkov`, `gitleaks`, `dockle`, `trufflehog`, `prowler`, `snyk`
  → Best practice: Use Docker agents or install via container (e.g., `docker run aquasec/trivy ...`) to avoid host pollution.

### Credentials (Manage Jenkins → Manage Credentials)

- `docker-cred` → Username/Password for Docker registry (Docker Hub/ECR)
- `kube-cred` → Kubeconfig or service account for Kubernetes
- `snyk-cred` → Snyk API token
- `sonar-cred` → SonarQube token
- `nexus-settings` → Config file ID for Maven settings.xml
- AWS credentials (for Prowler) – Use `withAWS` or IAM role on agent

### Best Practices

- Use explicit `@Library` with version pinning in production.
- Archive all scan reports (JSON/HTML) for auditing.
- Set `failOnHigh: true` / `exitCode: 1` for critical scans in prod pipelines.
- Run agents with Docker-in-Docker or Kubernetes pods for tool isolation.
- Test library changes in a separate branch before merging to `main`.

## Simple Usage Examples

Here are quick examples you can drop into your `Jenkinsfile` stages:

```groovy
stage('IaC Security Scan') {
    steps {
        scanCheckov(directory: 'terraform/', softFail: false)
        scanTerrascan(directory: 'k8s-manifests/', iacType: 'k8s', failOnHigh: true)
    }
}

stage('Secrets Scanning') {
    steps {
        scanGitleaks(failOnLeak: true)
        scanTruffleHog()
    }
}

stage('Container & Dependency Scans') {
    steps {
        scanTrivy(target: "${env.BACKEND_IMAGE_NAME}:${IMAGE_TAG}", exitCode: 1, severity: 'HIGH,CRITICAL')
        scanDockle("${env.FRONTEND_IMAGE_NAME}:latest", failOnError: true)
        scanOWASPDependencyCheck(scanPath: 'backend/', failOnHigh: true)
    }
}

stage('Code Quality') {
    steps {
        scanSonarQube(projectKey: 'my-devsecops-project')
        qualityGate(abortPipeline: true)
    }
}

stage('Build & Deploy') {
    steps {
        buildDocker(contextDir: 'frontend', dockerfile: 'frontend/Dockerfile', imageName: env.FRONTEND_IMAGE_NAME, tag: env.IMAGE_TAG)
        pushDocker(env.FRONTEND_IMAGE_NAME)
        artifactNexusDeploy(settingsFileId: 'nexus-settings')
        deployKubernetes(namespace: 'threetierapp', manifests: ['k8s/deployment.yml', 'k8s/service.yml'])
        waitForAlbUrl(ingressName: 'todo-app-ingress', namespace: 'threetierapp')
        zapDastScan("http://${env.K8S_URL}")
    }
}
```

Enjoy secure pipelines! 🚀
If you add more functions or improve these, update the README accordingly.
