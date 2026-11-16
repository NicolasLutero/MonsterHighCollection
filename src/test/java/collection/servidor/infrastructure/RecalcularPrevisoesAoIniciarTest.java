package collection.servidor.infrastructure;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

class RecalcularPrevisoesAoIniciarTest {

    @Test
    void recalculatesAfterApplicationReady() {
        AtualizarPrevisoes updater = mock(AtualizarPrevisoes.class);

        new RecalcularPrevisoesAoIniciar(updater).aoIniciar();

        verify(updater).atualizar();
    }

    @Test
    void logsRuntimeFailureInsteadOfBreakingApplicationStartup() {
        AtualizarPrevisoes updater = mock(AtualizarPrevisoes.class);
        doThrow(new IllegalStateException("service unavailable"))
                .when(updater).atualizar();

        new RecalcularPrevisoesAoIniciar(updater).aoIniciar();

        verify(updater).atualizar();
    }
}
