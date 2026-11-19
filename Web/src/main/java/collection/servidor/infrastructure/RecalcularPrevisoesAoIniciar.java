package collection.servidor.infrastructure;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@ConditionalOnProperty(name = "estimador.recalcular-ao-iniciar", matchIfMissing = true)
public class RecalcularPrevisoesAoIniciar {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(RecalcularPrevisoesAoIniciar.class);

    private final AtualizarPrevisoes atualizarPrevisoes;

    public RecalcularPrevisoesAoIniciar(AtualizarPrevisoes atualizarPrevisoes) {
        this.atualizarPrevisoes = atualizarPrevisoes;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void aoIniciar() {
        try {
            atualizarPrevisoes.atualizar();
        } catch (RuntimeException e) {
            LOGGER.error("Falha ao recalcular as previsões na inicialização.", e);
        }
    }
}
