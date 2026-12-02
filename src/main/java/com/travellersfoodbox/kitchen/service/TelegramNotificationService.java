package com.travellersfoodbox.kitchen.service;

import com.travellersfoodbox.kitchen.entity.OrderEntity;
import com.travellersfoodbox.kitchen.entity.OrderItemEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class TelegramNotificationService {

    private static final Logger log = LoggerFactory.getLogger(TelegramNotificationService.class);

    private final String botToken;
    private final String chatId;
    private final RestClient restClient = RestClient.create();

    public TelegramNotificationService(
            @Value("${app.telegram.bot-token:}") String botToken,
            @Value("${app.telegram.chat-id:}") String chatId) {
        this.botToken = botToken;
        this.chatId = chatId;
    }

    /** Sends an alert only when configured. Notification failure never changes the paid state. */
    public void sendPaidOrderAlert(OrderEntity order) {
        if (botToken == null || botToken.isBlank() || chatId == null || chatId.isBlank()) {
            log.info("Telegram is not configured; skipping alert for paid order {}", order.getId());
            return;
        }

        String message = buildMessage(order);
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("chat_id", chatId);
        payload.put("text", message);

        try {
            restClient.post()
                    .uri("https://api.telegram.org/bot" + botToken + "/sendMessage")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception exception) {
            // Do not log the exception URL: Telegram API URLs contain the bot token.
            log.warn("Telegram alert could not be sent for paid order {}. The order remains PAID.", order.getId());
        }
    }

    private String buildMessage(OrderEntity order) {
        StringBuilder message = new StringBuilder();
        message.append("NEW PAID ORDER\n")
                .append("Order ID: ").append(order.getId()).append('\n')
                .append("Customer: ").append(order.getCustomerName()).append('\n')
                .append("WhatsApp: ").append(order.getWhatsappNumber()).append('\n')
                .append("Station: ").append(order.getStation()).append('\n')
                .append("Train: ").append(order.getTrainNumber()).append('\n')
                .append("Travel date: ").append(order.getTravelDate()).append('\n')
                .append("Station arrival: ").append(order.getStationArrivalTime()).append('\n')
                .append("Items:").append('\n');

        for (OrderItemEntity item : order.getItems()) {
            message.append("- ").append(item.getItemName())
                    .append(" x ").append(item.getQuantity()).append('\n');
        }

        message.append("Total: Rs. ").append(order.getTotalAmount().toPlainString()).append('\n')
                .append("Payment: PAID\n")
                .append("Handover: outside the station");
        return message.toString();
    }
}
