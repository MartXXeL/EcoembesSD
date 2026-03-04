package es.deusto.sd.ecoembes;

import javax.swing.SwingUtilities;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

import es.deusto.sd.ecoembes.gui.EcoembesGUI;

@SpringBootApplication
@EnableFeignClients(basePackages = "es.deusto.sd.ecoembes.client")
public class EcoembesSdApplication {
	public static void main(String[] args) {
        System.setProperty("java.awt.headless", "false");

        SpringApplication.run(EcoembesSdApplication.class, args);

        SwingUtilities.invokeLater(() -> {
            new EcoembesGUI().setVisible(true);
        });
    }
}
