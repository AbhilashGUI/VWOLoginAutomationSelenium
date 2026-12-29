
pipeline {
    agent any

    tools {
        jdk 'Jdk_21'
        maven 'Maven-3.10.3'
    }

    stages {

        stage('Checkout') {
            steps {
                echo 'Checking out Selenium Automation Framework'
            }
        }

        stage('Verify Java and Maven') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
            }
        }
        stage('Clean Previous Allure Results') {
            steps {
                echo 'Cleaning previous Allure results...'
                bat 'if exist allure-results rmdir /s /q allure-results'
            }
        }

        stage('Execute Selenium Tests') {
            steps {
                bat 'mvn clean test -Dsurefire.suiteXmlFiles=testng.xml'
            }
        }
    }


    post {
        always {
            echo 'Publishing TestNG results...'

            testNG(
                reportFilenamePattern: '**/target/surefire-reports/testng-results.xml',
                showFailedBuilds: true
            )

            echo 'Publishing Allure report...'

            allure(
                includeProperties: false,
                jdk: '',
                results: [[path: 'allure-results']]
            )

            echo 'Selenium Jenkins pipeline execution completed.'
        }

        success {
            echo 'Selenium automation execution passed.'
        }

        failure {
            echo 'Selenium automation execution failed. Please check TestNG and Allure reports.'
        }
    }
}
