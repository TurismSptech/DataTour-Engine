package com.tourwise.notifications;

import com.tourwise.database.ConnectionFactory;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public abstract class NotificacaoService {
    private final SlackService slackService;
    private final ConnectionFactory connectionFactory;

    public NotificacaoService(SlackService slackService) {
        this.slackService = slackService;
        this.connectionFactory = new ConnectionFactory();
    }

    public abstract <T> void notificar(T objeto, T objeto1) throws Exception;

    protected SlackService getSlackService() {
        return slackService;
    }

    protected ConnectionFactory getConnectionFactory() {
        return connectionFactory;
    }

}
