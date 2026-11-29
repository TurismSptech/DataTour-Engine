package com.tourwise.notifications;

import com.slack.api.Slack;
import com.slack.api.methods.SlackApiException;
import com.slack.api.methods.response.chat.ChatPostMessageResponse;
import com.tourwise.javalogs.Log;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SlackService {
    private final String token;
    private final Slack slack;

    public SlackService(String token){
        this.token = token;
        this.slack = Slack.getInstance();
    }

    public void enviarMensagem(String canalId, String mensagem) throws SlackApiException, IOException {
        ChatPostMessageResponse response =
                slack.methods(token).chatPostMessage(req -> req
                        .channel(canalId)
                        .text(mensagem)
                );

        if (response.isOk()) {
            Log.log("Mensagem Enviada com Sucesso", "green");
        } else {
            System.out.println("Erro: " + response.getError());
        }
    }



}
