package com.banco.infrastructure.notification;

import com.banco.domain.movimiento.events.MovimientoRegistrado;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

@Component
public class WebSocketNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketNotifier(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMovimientoRegistrado(MovimientoRegistrado event) {
        String destino = "/topic/cuentas/" + event.getNumeroCuenta();
        Map<String, Object> payload = Map.of(
                "movimientoId",    event.getMovimientoId(),
                "numeroCuenta",    event.getNumeroCuenta(),
                "tipoMovimiento",  event.getTipoMovimiento().name(),
                "valor",           event.getValor(),
                "saldoResultante", event.getSaldoResultante(),
                "fecha",           event.getFecha().toString()
        );
        messagingTemplate.convertAndSend(destino, payload);
    }
}
