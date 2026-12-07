pipeline {
    agent { label 'built-in' }

    options {
        disableConcurrentBuilds()
        skipDefaultCheckout()
        timeout(time: 120, unit: 'MINUTES')
    }

    tools {
        maven 'maven'
    }

    parameters {
        string(name: 'LIBRARY_VERSION', defaultValue: 'v1.2.2', trim: true, description: 'Jenkins shared-library tag for this build')
        string(name: 'SONAR_PROJECT_KEY', defaultValue: 'shipping-api')
        string(name: 'IMAGE_NAME', defaultValue: 'shipping-api')
        string(name: 'JAR_PATH', defaultValue: 'target/shipping-api.jar')
        string(name: 'MAVEN_REPOSITORY_URL', defaultValue: 'http://nexus:8081/repository/maven-snapshots/')
        string(name: 'APP_PORT', defaultValue: '8080')
        string(name: 'HEALTH_PATH', defaultValue: '/health')
    }

    environment {
        REGISTRY_FOR_DOCKER = '127.0.0.1:8083'
        LAB_NETWORK = 'jenkins-devsecops_default'
    }

    stages {
        stage('Load shared library') {
            steps {
                library "jenkins-shared-library@${params.LIBRARY_VERSION}"
                script {
                    env.LAB_LIBRARY_LOADED = 'true'
                }
            }
        }

        stage('Checkout') {
            steps {
                script {
                    if (!(params.IMAGE_NAME ==~ /[a-z0-9]+([_-][a-z0-9]+)*/)) {
                        error('IMAGE_NAME must be a lowercase Docker repository name')
                    }
                    if (!(params.APP_PORT ==~ /[0-9]{1,5}/) ||
                        params.APP_PORT.toInteger() < 1 || params.APP_PORT.toInteger() > 65535) {
                        error('APP_PORT must be an integer between 1 and 65535')
                    }
                    if (!(params.HEALTH_PATH ==~ /\/[A-Za-z0-9_\/.-]*/)) {
                        error('HEALTH_PATH must be an HTTP path starting with /')
                    }
                    if (![
                        'http://nexus:8081/repository/maven-snapshots/',
                        'http://nexus:8081/repository/maven-releases/'
                    ].contains(params.MAVEN_REPOSITORY_URL)) {
                        error('Select one of the two lab Nexus Maven repositories')
                    }
                }
                deleteDir()
                checkout scm
                sh 'test -f app/pom.xml && mkdir -p app/reports'
            }
        }

        stage('ForgeAI Pipeline Intelligence') {
            steps {
                script {
                    catchError(
                        buildResult: 'SUCCESS',
                        stageResult: 'UNSTABLE',
                        catchInterruptions: false
                    ) {
                        def report = forgeAI(
                            analyzers: ['pipeline-advisor'],
                            sourceGlob: 'Jenkinsfile',
                            scope: 'all',
                            contextInfo: '''
                                Analyze CI/CD pipeline engineering only.

                                Focus on:
                                - Pipeline execution efficiency
                                - Stage parallelization
                                - Build and dependency caching
                                - Resource utilization
                                - Failure resilience and recovery
                                - Pipeline reliability
                                - Shared library usage
                                - Pipeline standardization
                                - CI/CD engineering best practices
                                - Reduction of build and delivery lead time

                                Do not analyze application source code.
                                Preserve existing security scans,
                                quality gates and promotion controls.
                            ''',
                            failOnCritical: false
                        )

                        echo "ForgeAI Pipeline Score: ${report.compositeScore}/10"
                        echo "ForgeAI Total Findings: ${report.totalFindings}"
                        echo "ForgeAI Critical Findings: ${report.criticalCount}"
                        echo "ForgeAI Failed Analyzers: ${report.failedAnalyzers}"
                        echo "ForgeAI Analysis Scope: ${report.analysisScope}"
                        echo "ForgeAI Files Analyzed: ${report.filesAnalyzed}"
                        echo "ForgeAI SARIF Report: ${report.sarifFile}"

                        if (report.failedAnalyzers) {
                            error("ForgeAI analyzers failed: ${report.failedAnalyzers}")
                        }
                    }
                }
            }
            post {
                always {
                    archiveArtifacts(
                        artifacts: 'forgeai-reports/**',
                        allowEmptyArchive: true
                    )
                }
            }
        }

        stage('Gitleaks') {
            steps {
                scanLabSecrets()
            }
        }

        stage('Maven build and tests') {
            steps {
                buildLabMavenApp(params.JAR_PATH)
            }
            post {
                always {
                    publishLabMavenTests()
                }
            }
        }

        stage('Semgrep and dependency checks') {
            steps {
                scanLabSourceAndDependencies(
                    jarPath: params.JAR_PATH,
                    imageName: params.IMAGE_NAME
                )
            }
        }

        stage('SonarQube analysis and Quality Gate') {
            steps {
                analyzeLabSonar(params.SONAR_PROJECT_KEY)
            }
        }

        stage('Docker build, Trivy and Syft') {
            steps {
                script {
                    env.CANDIDATE = buildLabImage(
                        env.REGISTRY_FOR_DOCKER,
                        params.IMAGE_NAME
                    )
                }
            }
        }

        stage('Publish to Nexus') {
            steps {
                publishLabToNexus(
                    registry: env.REGISTRY_FOR_DOCKER,
                    candidate: env.CANDIDATE,
                    imageName: params.IMAGE_NAME,
                    jarPath: params.JAR_PATH,
                    mavenRepositoryUrl: params.MAVEN_REPOSITORY_URL
                )
            }
        }

        stage('Disposable deployment and ZAP') {
            steps {
                testLabDeployment(
                    network: env.LAB_NETWORK,
                    appPort: params.APP_PORT,
                    healthPath: params.HEALTH_PATH,
                    smokePath: '/quote/750',
                    expectedBody: '550',
                    zapPort: '18092'
                )
            }
        }

        stage('Monitoring connections') {
            steps {
                checkLabMonitoring()
            }
        }

        stage('Promotion approval') {
            steps {
                approveLabPromotion(15)
            }
        }
    }

    post {
        always {
            script {
                if (env.LAB_LIBRARY_LOADED == 'true') {
                    archiveLabReports()
                }
            }
        }
    }
}