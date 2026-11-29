package com.tourwise.notifications;

import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

public class NotificarAdms extends NotificacaoService{
    private final String CANAL_ADM;

    public NotificarAdms(SlackService slackService) {
        super(slackService);
        this.CANAL_ADM = getConnectionFactory().getJdbcTemplate().queryForObject("SELECT tipo_notificacao FROM tipos_notificacoes WHERE id_tipos_notificacoes = 1", String.class);
    }

    @Override
    public <T> void notificar(T arquivos, T registros) throws Exception {
        JdbcTemplate template = getConnectionFactory().getJdbcTemplate();

        String mensagem = "Olá! O DataTour-Engine foi executado e encerrado com sucesso!\n\n" +
                "Horario de execução:" + template.queryForObject("SELECT data_hora_log FROM java_logs WHERE id_logs = (SELECT MAX(id_logs) FROM java_logs WHERE mensagem = 'Programa iniciado')", LocalDateTime.class) + "\n" +
                "Horario de encerramento:" + template.queryForObject("SELECT data_hora_log FROM java_logs WHERE id_logs = (SELECT MAX(id_logs) FROM java_logs WHERE mensagem = 'Programa encerrado')", LocalDateTime.class) + "\n" +
                "Arquivos Gravados: " + arquivos.toString() + "\n" +
                "Foram registrados " + registros + " novos dados de hotéis\n" +
                "Status: Concluído";

        getSlackService().enviarMensagem(CANAL_ADM, mensagem);
    }

}
