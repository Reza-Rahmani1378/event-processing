package com.rezarahmani.eventprocessing.service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rezarahmani.eventprocessing.model.AddEvent;
import com.rezarahmani.eventprocessing.service.AddEventService;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

class MessageConsumerTest {
    private final AddEventService service = mock(AddEventService.class);
    private final MessageConsumer consumer = new MessageConsumer(service, new ObjectMapper(), new ModelMapper());

    @Test
    void mapsImpressionDetailsWithoutAddingAClick() {
        consumer.impressionEventConsumer("""
                {
                  "requestId": "request-1",
                  "adId": "ad-42",
                  "addTitle": "Weekend sale",
                  "advertiserCost": 2.75,
                  "appId": "app-7",
                  "appTitle": "Store",
                  "impressionTime": 5
                }
                """);

        verify(service).saveAddEvent(AddEvent.builder()
                .requestId("request-1")
                .adId("ad-42")
                .addTitle("Weekend sale")
                .advertiserCost(2.75)
                .appId("app-7")
                .appTitle("Store")
                .impressionTime(5L)
                .build());
    }

    @Test
    void mapsClickTimeAndRequestIdWithoutImpressionDetails() {
        consumer.clickEventConsumer("""
                {"requestId": "request-2", "clickTime": 150}
                """);

        verify(service).saveAddEvent(AddEvent.builder()
                .requestId("request-2")
                .clickTime(150L)
                .build());
    }

    @Test
    void rejectsMalformedClickBeforeCallingTheService() {
        assertThatThrownBy(() -> consumer.clickEventConsumer("{\"requestId\": \"request-3\","))
                .isInstanceOf(JsonProcessingException.class);

        verifyZeroInteractions(service);
    }
}
