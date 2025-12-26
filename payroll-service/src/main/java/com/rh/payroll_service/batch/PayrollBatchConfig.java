package com.rh.payroll_service.batch;

import com.rh.payroll_service.client.EmployeeClient;
import com.rh.payroll_service.dto.EmployeeDTO;
import com.rh.payroll_service.model.FichePaie;
import com.rh.payroll_service.repository.FichePaieRepository;
import com.rh.payroll_service.service.PayrollCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class PayrollBatchConfig {

    private final EmployeeClient employeeClient;
    private final PayrollCalculationService calculationService;
    private final FichePaieRepository fichePaieRepository;

    @Bean
    public Job generationPaieJob(JobRepository jobRepository, Step generationPaieStep) {
        return new JobBuilder("generationPaieJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(generationPaieStep)
                .build();
    }

    @Bean
    public Step generationPaieStep(JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {
        return new StepBuilder("generationPaieStep", jobRepository)
                .<EmployeeDTO, FichePaie>chunk(10, transactionManager)
                .reader(employeeReader())
                .processor(payrollProcessor())
                .writer(payrollWriter())
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(10)
                .build();
    }

    @Bean
    public ItemReader<EmployeeDTO> employeeReader() {
        // Utiliser un reader lazy qui ne charge les données qu'à l'exécution
        return new ItemReader<EmployeeDTO>() {
            private List<EmployeeDTO> employees;
            private int currentIndex = 0;

            @Override
            public EmployeeDTO read() {
                // Charger les employés seulement lors de la première lecture
                if (employees == null) {
                    try {
                        log.info("Chargement de la liste des employés actifs...");
                        employees = employeeClient.getEmployeesByStatus("ACTIF");
                        log.info("{} employés actifs trouvés", employees.size());
                        currentIndex = 0;
                    } catch (Exception e) {
                        log.error("Erreur lors du chargement des employés: {}", e.getMessage());
                        employees = List.of(); // Liste vide en cas d'erreur
                    }
                }

                if (currentIndex < employees.size()) {
                    return employees.get(currentIndex++);
                }
                return null; // Fin de la lecture
            }
        };
    }

    @Bean
    public ItemProcessor<EmployeeDTO, FichePaie> payrollProcessor() {
        return employee -> {
            try {
                LocalDate now = LocalDate.now();
                Integer mois = now.getMonthValue();
                Integer annee = now.getYear();

                // Vérifier si la fiche existe déjà
                if (fichePaieRepository.findByEmployeIdAndMoisAndAnnee(
                        employee.getId(), mois, annee).isPresent()) {
                    log.warn("Fiche de paie déjà existante pour l'employé {}", employee.getId());
                    return null;
                }

                log.info("Traitement de la paie pour l'employé {} - {} {}",
                        employee.getId(), employee.getLastName(), employee.getFirstName());

                return calculationService.calculerPaie(employee.getId(), mois, annee);
            } catch (Exception e) {
                log.error("Erreur lors du calcul de la paie pour l'employé {}: {}",
                        employee.getId(), e.getMessage());
                throw e;
            }
        };
    }

    @Bean
    public ItemWriter<FichePaie> payrollWriter() {
        return items -> {
            List<FichePaie> fichesToSave = items.getItems().stream()
                    .filter(fiche -> fiche != null)
                    .collect(Collectors.toList());

            if (!fichesToSave.isEmpty()) {
                fichePaieRepository.saveAll(fichesToSave);
                log.info("{} fiches de paie enregistrées", fichesToSave.size());
            }
        };
    }
}
