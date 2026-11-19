package collection.servidor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApplicationBootstrapTest {

    @Test
    void delegatesStartupUsingTheApplicationClassAndArguments() {
        AtomicReference<Class<?>> source = new AtomicReference<>();
        AtomicReference<String[]> receivedArgs = new AtomicReference<>();

        ServidorApplication.start(
                new String[]{"--spring.main.web-application-type=none"},
                (applicationClass, args) -> {
                    source.set(applicationClass);
                    receivedArgs.set(args);
                });

        assertEquals(ServidorApplication.class, source.get());
        assertArrayEquals(new String[]{"--spring.main.web-application-type=none"}, receivedArgs.get());
    }

    @Test
    void mainStartsTheApplicationWithoutRunningStartupRecalculationWhenDisabled() {
        ServidorApplication.main(new String[]{
                "--spring.main.web-application-type=none",
                "--estimador.recalcular-ao-iniciar=false",
                "--estimador.servico.embutido.enabled=false"
        });
    }

    @Test
    void configuresServletContainerWithTheApplicationClass() {
        ServletInitializer initializer = new ServletInitializer();
        SpringApplicationBuilder builder = mock(SpringApplicationBuilder.class);
        when(builder.sources(ServidorApplication.class)).thenReturn(builder);

        assertEquals(builder, initializer.configure(builder));
        verify(builder).sources(ServidorApplication.class);
    }
}
