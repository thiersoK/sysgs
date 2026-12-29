package cd.elshaddai.sysgs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
//@EnableJpaAuditing // Active l'audit automatique (created_at, updated_at)
@EnableScheduling  // Active les jobs cron pour le recouvrement (👈 Active le support des tâches planifiées CRON)
public class    SysgsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SysgsApplication.class, args);
	}

}
