pipeline {
  agent any

  tools {
    jdk 'JDK-17'
    maven 'Maven-3.9.6'
  }

  environment {
    STAGING_HOST = 'staging.example.com'
    PROD_HOST = 'prod.example.com'
    DEPLOY_USER = 'deployer'
    SSH_CRED_ID = 'deploy-ssh-key'
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Build & Test') {
      steps {
        sh 'mvn -B clean test'
      }
      post {
        always {
          junit '**/target/surefire-reports/*.xml'
        }
      }
    }

    stage('Package') {
      steps {
        sh 'mvn -B -DskipTests package'
        archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
      }
    }

    stage('Deploy to Staging') {
      steps {
        sshagent (credentials: [env.SSH_CRED_ID]) {
          sh """
          RELEASE_DIR=/opt/bookstore/releases/${BUILD_NUMBER}
          ssh ${DEPLOY_USER}@${STAGING_HOST} 'mkdir -p ${RELEASE_DIR}'
          scp target/*.jar ${DEPLOY_USER}@${STAGING_HOST}:${RELEASE_DIR}/app.jar
          ssh ${DEPLOY_USER}@${STAGING_HOST} 'ln -sfn ${RELEASE_DIR} /opt/bookstore/current && sudo systemctl restart bookstore'
          """
        }
      }
    }

    stage('Integration Test on Staging') {
      steps {
        sshagent (credentials: [env.SSH_CRED_ID]) {
          sh "ssh ${DEPLOY_USER}@${STAGING_HOST} 'curl -sSf http://localhost:8080/actuator/health'"
        }
      }
    }

    stage('Promote to Production') {
      steps {
        sshagent (credentials: [env.SSH_CRED_ID]) {
          sh """
          RELEASE_DIR=/opt/bookstore/releases/${BUILD_NUMBER}
          ssh ${DEPLOY_USER}@${PROD_HOST} 'mkdir -p ${RELEASE_DIR}'
          scp target/*.jar ${DEPLOY_USER}@${PROD_HOST}:${RELEASE_DIR}/app.jar
          ssh ${DEPLOY_USER}@${PROD_HOST} 'ln -sfn ${RELEASE_DIR} /opt/bookstore/current && sudo systemctl restart bookstore'
          ssh ${DEPLOY_USER}@${PROD_HOST} 'curl -sSf http://localhost:8080/actuator/health'
          """
        }
      }
    }
  }

  post {
    success {
      echo 'Build and deployment successful.'
      withCredentials([usernamePassword(credentialsId: 'github-token', usernameVariable: 'GIT_USER', passwordVariable: 'GIT_TOKEN')]) {
        sh "git tag -a v${BUILD_NUMBER} -m 'Release ${BUILD_NUMBER}' && git push https://${GIT_USER}:${GIT_TOKEN}@github.com/YOUR_USER/YOUR_REPO.git --tags"
      }
    }
    failure {
      echo 'Pipeline failed. See console logs.'
    }
  }
}
