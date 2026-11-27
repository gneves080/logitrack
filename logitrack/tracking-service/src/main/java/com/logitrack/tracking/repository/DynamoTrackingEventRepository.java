package com.logitrack.tracking.repository;

import com.logitrack.tracking.entity.TrackingEvent;
import com.logitrack.tracking.exception.TrackingStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class DynamoTrackingEventRepository implements TrackingEventRepository {

    private final DynamoDbClient client;
    private final String table;

    public DynamoTrackingEventRepository(DynamoDbClient client, @Value("${tracking.table}") String table) {
        this.client = client;
        this.table = table;
    }

    @Override
    public void save(TrackingEvent event) {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("orderId", s(event.orderId()));
        item.put("sortKey", s(event.sortKey()));
        item.put("eventType", s(event.eventType()));
        item.put("description", s(event.description()));
        item.put("occurredAt", s(event.occurredAt().toString()));
        item.put("source", s(event.source()));
        if (event.customerId() != null) {
            item.put("customerId", s(event.customerId()));
        }
        try {
            client.putItem(PutItemRequest.builder().tableName(table).item(item).build());
        } catch (SdkException e) {
            throw new TrackingStorageException("Falha ao gravar evento de rastreamento no DynamoDB", e);
        }
    }

    @Override
    public List<TrackingEvent> findByOrderId(String orderId) {
        try {
            QueryRequest request = QueryRequest.builder()
                    .tableName(table)
                    .keyConditionExpression("orderId = :id")
                    .expressionAttributeValues(Map.of(":id", s(orderId)))
                    .scanIndexForward(true)
                    .build();
            return client.query(request).items().stream().map(this::toEntity).toList();
        } catch (SdkException e) {
            throw new TrackingStorageException("Falha ao consultar o histórico no DynamoDB", e);
        }
    }

    private TrackingEvent toEntity(Map<String, AttributeValue> item) {
        return new TrackingEvent(
                item.get("orderId").s(),
                item.get("sortKey").s(),
                item.get("eventType").s(),
                item.get("description").s(),
                Instant.parse(item.get("occurredAt").s()),
                item.get("source").s(),
                item.containsKey("customerId") ? item.get("customerId").s() : null);
    }

    private static AttributeValue s(String value) {
        return AttributeValue.builder().s(value).build();
    }
}
