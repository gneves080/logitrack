package com.logitrack.tracking.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

/** Garante que a tabela existe no startup (com novas tentativas enquanto o LocalStack termina de subir). */
@Component
public class TrackingTableInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TrackingTableInitializer.class);
    private static final int MAX_ATTEMPTS = 10;

    private final DynamoDbClient client;
    private final String table;

    public TrackingTableInitializer(DynamoDbClient client, @Value("${tracking.table}") String table) {
        this.client = client;
        this.table = table;
    }

    @Override
    public void run(ApplicationArguments args) throws InterruptedException {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                ensureTable();
                return;
            } catch (SdkException e) {
                log.warn("DynamoDB indisponível (tentativa {}/{}): {}", attempt, MAX_ATTEMPTS, e.getMessage());
                Thread.sleep(3000);
            }
        }
        throw new IllegalStateException("Não foi possível preparar a tabela " + table + " no DynamoDB");
    }

    private void ensureTable() {
        try {
            client.describeTable(DescribeTableRequest.builder().tableName(table).build());
            log.info("Tabela DynamoDB {} já existe", table);
        } catch (ResourceNotFoundException e) {
            client.createTable(CreateTableRequest.builder()
                    .tableName(table)
                    .keySchema(
                            KeySchemaElement.builder().attributeName("orderId").keyType(KeyType.HASH).build(),
                            KeySchemaElement.builder().attributeName("sortKey").keyType(KeyType.RANGE).build())
                    .attributeDefinitions(
                            AttributeDefinition.builder().attributeName("orderId").attributeType(ScalarAttributeType.S).build(),
                            AttributeDefinition.builder().attributeName("sortKey").attributeType(ScalarAttributeType.S).build())
                    .billingMode(BillingMode.PAY_PER_REQUEST)
                    .build());
            log.info("Tabela DynamoDB {} criada", table);
        }
    }
}
