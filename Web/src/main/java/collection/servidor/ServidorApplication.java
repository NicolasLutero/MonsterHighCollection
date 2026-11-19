package collection.servidor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ServidorApplication {

    public static void main(String[] args) {
        start(args, SpringApplication::run);
    }

    static void start(String[] args, ApplicationStarter starter) {
        starter.start(ServidorApplication.class, args);
    }

    @FunctionalInterface
    interface ApplicationStarter {
        void start(Class<?> source, String[] args);
    }

}
