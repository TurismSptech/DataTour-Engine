package com.tourwise.notifications;

public class NotificarUsuarios extends NotificacaoService{
    private final String CANAL_USUARIOS;

    public NotificarUsuarios(SlackService slackService) {
        super(slackService);
        this.CANAL_USUARIOS = getConnectionFactory().getJdbcTemplate().queryForObject("SELECT tipo_notificacao FROM tipos_notificacoes WHERE id_tipos_notificacoes = 2", String.class);

    }

    @Override
    public <T> void notificar(T arquivo, T registros) throws Exception {
        String mensagem = "Olá! Novos dados estão disponíveis no Tourwise!\n\n" +
                "Arquivo: " + arquivo + "\n" +
                "Foram registrados " + registros + " novos dados de hotéis\n" +
                "Status: Concluído";


        getSlackService().enviarMensagem(CANAL_USUARIOS, mensagem);
    }

}
