package br.com.estoque;

import java.awt.Desktop;
import java.net.URI;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class EstoqueVeiculosApplication {

    private static final Logger log = LoggerFactory.getLogger(EstoqueVeiculosApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(EstoqueVeiculosApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {
        try {
            String applicationUrl = "http://localhost:8080/";
            String operatingSystem = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);

            if (operatingSystem.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", applicationUrl).start();
                log.info("Abrindo a aplicacao no navegador: {}", applicationUrl);
                return;
            }

            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(URI.create(applicationUrl));
                    log.info("Abrindo a aplicacao no navegador: {}", applicationUrl);
                }
            }
        } catch (Exception exception) {
            log.warn("Nao foi possivel abrir o navegador automaticamente.", exception);
        }
    }
}
