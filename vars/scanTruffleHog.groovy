// vars/scanTruffleHog.groovy
def call(String repoUrl = env.GIT_URL) {
    sh """
        echo "Running TruffleHog..."
        trufflehog git ${repoUrl} --json --no-update --fail > trufflehog-report.json || true
        if [ -s trufflehog-report.json ]; then
            echo "⚠️ Secrets found!"
            cat trufflehog-report.json
            // error("Secrets detected - failing pipeline")   ← strict banana chahiye production mein
        else
            echo "✅ No secrets"
        fi
    """
}