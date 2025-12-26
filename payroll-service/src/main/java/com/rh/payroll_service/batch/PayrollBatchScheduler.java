package com.rh.payroll_service.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class PayrollBatchScheduler {

    private final JobLauncher jobLauncher;
    private final Job generationPaieJob;

    // Exécution le premier jour de chaque mois à minuit
    @Scheduled(cron = "${app.payroll.batch.cron:0 0 1 * * ?}")
    public void executePayrollGeneration() {
        try {
            log.info("Démarrage du job de génération automatique des fiches de paie");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLocalDateTime("executionTime", LocalDateTime.now())
                    .toJobParameters();
            
            jobLauncher.run(generationPaieJob, jobParameters);
            
            log.info("Job de génération des fiches de paie terminé avec succès");
        } catch (Exception e) {
            log.error("Erreur lors de l'exécution du job de génération des fiches de paie", e);
        }
    }
}
