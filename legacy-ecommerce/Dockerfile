
# Stage 1: Build
FROM maven:3.8-eclipse-temurin-8 AS builder

WORKDIR /build

# Copy dependency files first
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: WildFly Runtime
FROM quay.io/wildfly/wildfly:26.1.3.Final-jdk11

ENV WILDFLY_HOME=/opt/jboss/wildfly \
    JBOSS_HOME=/opt/jboss/wildfly \
    DEPLOYMENT_DIR=/opt/jboss/wildfly/standalone/deployments

USER root

# Download Oracle JDBC driver
RUN mkdir -p ${WILDFLY_HOME}/modules/system/layers/base/com/oracle/jdbc/main && \
    curl -L -o ${WILDFLY_HOME}/modules/system/layers/base/com/oracle/jdbc/main/ojdbc8.jar \
    https://download.oracle.com/otn-pub/otn_software/jdbc/219/ojdbc8.jar

# Create Oracle JDBC module.xml
RUN cat > ${WILDFLY_HOME}/modules/system/layers/base/com/oracle/jdbc/main/module.xml <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.3" name="com.oracle.jdbc">
    <resources>
        <resource-root path="ojdbc8.jar"/>
    </resources>
    <dependencies>
        <module name="javax.api"/>
        <module name="javax.transaction.api"/>
    </dependencies>
</module>
EOF

# Create WildFly CLI configuration script
RUN cat > /tmp/configure-wildfly.cli <<'EOF'
embed-server --server-config=standalone-full.xml

# Add Oracle datasource
/subsystem=datasources/jdbc-driver=oracle:add(driver-name=oracle,driver-module-name=com.oracle.jdbc,driver-class-name=oracle.jdbc.OracleDriver,driver-xa-datasource-class-name=oracle.jdbc.xa.client.OracleXADataSource)

data-source add \
    --name=EcommerceDS \
    --jndi-name=java:/datasources/EcommerceDS \
    --driver-name=oracle \
    --connection-url=jdbc:oracle:thin:@${env.DB_HOST:oracle-db}:${env.DB_PORT:1521}/${env.DB_NAME:XEPDB1} \
    --user-name=${env.DB_USER:ecommerce} \
    --password=${env.DB_PASSWORD:ecommerce123} \
    --use-ccm=true \
    --max-pool-size=20 \
    --min-pool-size=5 \
    --pool-prefill=true \
    --enabled=true \
    --valid-connection-checker-class-name=org.jboss.jca.adapters.jdbc.extensions.oracle.OracleValidConnectionChecker \
    --exception-sorter-class-name=org.jboss.jca.adapters.jdbc.extensions.oracle.OracleExceptionSorter

# Add JMS queue for notifications
/subsystem=messaging-activemq/server=default/jms-queue=NotificationQueue:add(entries=["java:/jms/queue/NotificationQueue"])

# Save and stop
stop-embedded-server
EOF

# Run the configuration
RUN ${WILDFLY_HOME}/bin/jboss-cli.sh --file=/tmp/configure-wildfly.cli

# Create management user
RUN ${WILDFLY_HOME}/bin/add-user.sh admin admin123 --silent

# Fix permissions
RUN chown -R jboss:jboss ${WILDFLY_HOME}/standalone && \
    chmod -R 755 ${WILDFLY_HOME}/standalone

# Switch back to jboss user
USER jboss

COPY --chown=jboss:jboss --from=builder /build/target/legacy-ecommerce.war ${DEPLOYMENT_DIR}/

EXPOSE 8080 9990

HEALTHCHECK --interval=30s --timeout=10s --retries=5 --start-period=120s \
  CMD curl -f http://localhost:9990/health || exit 1

CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-c", "standalone-full.xml", "-b", "0.0.0.0", "-bmanagement", "0.0.0.0"]
