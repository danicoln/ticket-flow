package br.com.estudo.ticket_flow.integration.notification;

import br.com.estudo.ticket_flow.entity.Chamado;
import br.com.estudo.ticket_flow.entity.Comentario;

public interface NotificationIntegrationService {

    void notificarChamadoCriado(Chamado chamado);

    void notificarChamadoAtribuido(Chamado chamado);

    void notificarChamadoResolvido(Chamado chamado);

    void notificarComentarioAdicionado(Comentario comentario);
}
