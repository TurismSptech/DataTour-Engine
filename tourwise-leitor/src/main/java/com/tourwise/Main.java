 package com.tourwise;

import com.tourwise.S3.S3Provider;
import com.tourwise.database.InsertData;
import com.tourwise.excel.LeitorPlanilha;
import com.tourwise.model.Hospedagem;
import com.tourwise.javalogs.Log;
import com.tourwise.notifications.NotificacaoService;
import com.tourwise.notifications.NotificarAdms;
import com.tourwise.notifications.NotificarUsuarios;
import com.tourwise.notifications.SlackService;
import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.endpoints.internal.Value;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        S3Client s3Client = new S3Provider().getS3Client();

        Dotenv dotenv = Dotenv.load();

        SlackService slackServiceUsers = new SlackService(dotenv.get("SLACK_API_TOKEN_USERS"));
        SlackService slackServiceDevs = new SlackService(dotenv.get("SLACK_API_TOKEN_DEV"));
        NotificacaoService notificacaoServiceUsers = new NotificacaoService(slackServiceUsers);
        NotificacaoService notificacaoServiceDev = new NotificacaoService(slackServiceDevs);

        Integer qtdHosp = 0;

        InsertData insert = new InsertData();

        List<String> arquivosLidos = new ArrayList<>();

        Log.log("Programa iniciado", "");

        Log.log("Procurando planilhas no S3", "");

        List<S3Object> planilhas;

        try {
            ListObjectsRequest requisicao = ListObjectsRequest.builder()
                    .bucket("tourwise")
                    .build();

            planilhas = s3Client.listObjects(requisicao).contents();
        } catch (S3Exception e) {
            System.err.println("Erro ao buscar planilhas do S3 " + e.getMessage());
            return;
        }

        if (!planilhas.isEmpty()) {
            Log.log(planilhas.size() + " planilhas encontradas", "green");
        } else {
            Log.log("Nenhuma planilha encontrada", "");
            Log.log("Programa encerrado", "blue");
            return;
        }

        Log.log("Buscando planilhas já inseridas no BD", "");

        List<String> nomePlanilhasLidas = insert.buscarPlanilhasLidas();

        Log.log(nomePlanilhasLidas.size() + " planilha(s) encontrada(s) no BD", "");

        Boolean temPlanilhaNova = false;

        Log.log("Verificando se há planilhas não lidas", "");

        for (S3Object arquivo : planilhas) {
            if (!nomePlanilhasLidas.contains(arquivo.key())) {
                temPlanilhaNova = true;

                Log.log("Planilha não lida encontrada: " + arquivo.key(), "green");

                GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                        .bucket("tourwise")
                        .key(arquivo.key())
                        .build();

                Log.log("Iniciando gravação da planilha " + arquivo.key() + " no BD", "blue");

                List<Hospedagem> hospedagens;

                try (InputStream inputStream = s3Client.getObject(
                        getObjectRequest,
                        ResponseTransformer.toInputStream())) {

                    hospedagens = new LeitorPlanilha().ler(inputStream);
                }

                Integer qtdRegistroIncompleto = 0;

                for (int i = 0; i < hospedagens.size(); i++) {
                    if (!insert.temTodosAtributosPreenchidos(hospedagens.get(i))) {
                        qtdRegistroIncompleto++;
                    }
                    insert.insertHosp(hospedagens.get(i));
                }

                Log.log("Inserção da planilha " + arquivo.key() + " finalizada", "green");

                if (qtdRegistroIncompleto != 0) {
                    Log.log(qtdRegistroIncompleto + " registros possuem dados incompletos", "yellow");
                }

                Log.log(hospedagens.size() + " registros encontrados", "blue");
                Log.log("Registrando no banco que a planilha já foi lida", "green");
                Log.log("Notificando via Slack sobre a nova planilha", "blue");


                insert.gravarNomeDePlanilhaLida(arquivo.key());
                arquivosLidos.add(arquivo.key());
                notificacaoServiceUsers.notificarNovosDados(arquivo.key(), hospedagens.size());
                qtdHosp = hospedagens.size();
            }
        }

        Log.log("Nenhuma planilha nova encontrada", "yellow");
        Log.log("Programa encerrado", "blue");
        notificacaoDev.notificar(arquivosLidos, qtdHosp);
    }
}
