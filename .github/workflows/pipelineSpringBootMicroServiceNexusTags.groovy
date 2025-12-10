# Anchors for repeated scripts
script_shared1_def: &script_shared1
  script:
    - target
stages:
  - build
  - analyze
  - archive
variables:
  GLOBAL_CACHE: 'true'
  MAVEN_OPTS: -Xmx512m
BUILD:
  stage: build
  script:
    - mvn clean install -Dmaven.test.failure.ignore=true -U -s ${MVN_SETTINGS}
ANALYZE:
  stage: analyze
  script:
    - '# Unstash target'
    - '# junit report **/target/surefire-reports/TEST-*.xml'
    - "NOTE: Parallel stage 'Analyze' contains parallel branches"
  artifacts:
    reports:
      junit:
        - '**/target/surefire-reports/TEST-*.xml'
ANALYZE_JUNIT:
  stage: analyze
  script:
    - '*script_shared1'
ANALYZE_NEXUS_IQ:
  stage: analyze
  script:
    - '*script_shared1'
ANALYZE_SONARQUBE:
  stage: analyze
  script:
    - target
    - mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar
ARCHIVE:
  stage: archive
  script:
    - ls -la /
    - ls -la /.m2
    - '# Unstash target'
    - '# archive artifacts target/*.jar'
    - "NOTE: Parallel stage 'Archive' contains parallel branches"
  artifacts:
    paths:
      - target/*.jar
      - target/*.jar
ARCHIVE_DOCKER_BUILD_AND_PUSH:
  stage: archive
  script:
    - '*script_shared1'
ARCHIVE_PUSH_TO_NEXUS:
  stage: archive
  script:
    - ls -la /
    - ls -la /.m2
    - target
    - cat ${MVN_SETTINGS}
    - mvn help:effective-settings -s ${MVN_SETTINGS}
    - mvn deploy -Dmaven.test.skip=true -e -s ${MVN_SETTINGS}
