// Representative enterprise pipeline (Veracode + Jenkins world).
// This is the pipeline a Devin-authored PR targets: the same quality and security gates the
// team already runs. It is included as a talking point / target environment; the runnable
// gates in this repo are JaCoCo (coverage) and SpotBugs+FindSecBugs (SAST), which stand in
// for the SonarQube and Veracode stages below.
pipeline {
    agent any

    tools {
        jdk 'jdk-17'
        maven 'maven-3.9'
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn -B clean compile'
            }
        }

        stage('Unit Tests + Coverage Gate') {
            // JaCoCo coverage gate: fails below the configured threshold.
            steps {
                sh 'mvn -B verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    jacoco execPattern: 'target/jacoco.exec'
                }
            }
        }

        stage('SonarQube Quality Gate') {
            // Threshold is defined on the Sonar server and attached to the projectKey;
            // changing it there flows through here automatically.
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh 'mvn -B sonar:sonar -Dsonar.qualitygate.wait=true'
                }
            }
        }

        stage('Security Scan (Veracode Pipeline Scan)') {
            // Critical/High flaws fail the build. Local stand-in: mvn -Psecurity spotbugs:check
            steps {
                sh 'mvn -B clean package -DskipTests'
                veracode applicationName: 'Account Service',
                         scanName: "${env.BUILD_TAG}",
                         uploadIncludesPattern: 'target/account-service-*.jar',
                         criticality: 'High',
                         failBuildOnPolicyFail: true
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t account-service:${BUILD_NUMBER} .'
            }
        }

        stage('Container Scan (Trivy)') {
            steps {
                sh 'trivy image --severity HIGH,CRITICAL --exit-code 1 account-service:${BUILD_NUMBER}'
            }
        }
    }

    post {
        success {
            echo 'All gates green — ready for human review and merge.'
        }
    }
}
