package javabook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// Classe que inicia o sistema. É ela que o ▶ do IntelliJ executa.
// @SpringBootApplication liga a configuração automática do Spring e faz ele procurar
// as outras classes (controllers, serviços, repositórios) a partir deste pacote.
// @EnableScheduling liga as tarefas agendadas, como a atualização dos avisos (RF12).
@SpringBootApplication
@EnableScheduling
public class JavaBookApplication {

	// Ponto de entrada de todo programa Java. O Spring sobe o servidor web na porta 8080,
	// conecta ao banco H2 e cria os objetos de todas as classes marcadas.
	public static void main(String[] args) {
		SpringApplication.run(JavaBookApplication.class, args);
	}

}
