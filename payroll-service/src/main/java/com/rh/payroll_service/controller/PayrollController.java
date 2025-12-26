package com.rh.payroll_service.controller;

import com.rh.payroll_service.dto.CalculPaieRequest;
import com.rh.payroll_service.dto.FichePaieDTO;
import com.rh.payroll_service.service.PayrollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/paie")
@RequiredArgsConstructor
@Slf4j
public class PayrollController {

    private final PayrollService payrollService;
    private final JobLauncher jobLauncher;
    private final Job generationPaieJob;

    @GetMapping
    public ResponseEntity<List<FichePaieDTO>> getAllFichesPaie() {
        log.info("GET /api/paie - Récupération de toutes les fiches de paie");
        List<FichePaieDTO> fiches = payrollService.getAllFichesPaie();
        return ResponseEntity.ok(fiches);
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<FichePaieDTO>> getFichesPaieByEmployee(@PathVariable Long employeeId) {
        log.info("GET /api/paie/employee/{} - Récupération des fiches de paie", employeeId);
        List<FichePaieDTO> fiches = payrollService.getFichesPaieByEmploye(employeeId);
        return ResponseEntity.ok(fiches);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FichePaieDTO> getFichePaieById(@PathVariable Long id) {
        log.info("GET /api/paie/{} - Récupération de la fiche de paie", id);
        FichePaieDTO fiche = payrollService.getFichePaieById(id);
        return ResponseEntity.ok(fiche);
    }

    @GetMapping("/mois/{mois}/annee/{annee}")
    public ResponseEntity<List<FichePaieDTO>> getFichesPaieByPeriode(
            @PathVariable Integer mois,
            @PathVariable Integer annee) {
        log.info("GET /api/paie/mois/{}/annee/{} - Récupération des fiches de paie", mois, annee);
        List<FichePaieDTO> fiches = payrollService.getFichesPaieByPeriode(mois, annee);
        return ResponseEntity.ok(fiches);
    }

    @PostMapping("/calculer")
    public ResponseEntity<FichePaieDTO> calculerPaie(@Valid @RequestBody CalculPaieRequest request) {
        log.info("POST /api/paie/calculer - Calcul de la paie pour l'employé {} - {}/{}", 
                request.getEmployeId(), request.getMois(), request.getAnnee());
        FichePaieDTO fiche = payrollService.calculerPaie(
                request.getEmployeId(), 
                request.getMois(), 
                request.getAnnee()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(fiche);
    }

    @PostMapping("/generer/{employeeId}")
    public ResponseEntity<FichePaieDTO> genererFichePaie(@PathVariable Long employeeId) {
        log.info("POST /api/paie/generer/{} - Génération de la fiche de paie", employeeId);
        try {
            FichePaieDTO fiche = payrollService.genererFichePaie(employeeId);
            return ResponseEntity.status(HttpStatus.CREATED).body(fiche);
        } catch (IllegalArgumentException e) {
            log.error("Erreur de validation lors de la génération de la paie pour l'employé {}: {}", employeeId, e.getMessage());
            throw e; // Sera géré par @ControllerAdvice si présent
        } catch (Exception e) {
            log.error("Erreur lors de la génération de la paie pour l'employé {}", employeeId, e);
            throw new RuntimeException("Erreur lors de la génération de la fiche de paie: " + e.getMessage(), e);
        }
    }

    @PostMapping("/generer-tous")
    public ResponseEntity<List<FichePaieDTO>> genererToutesFichesPaie() {
        log.info("POST /api/paie/generer-tous - Génération de toutes les fiches de paie");
        List<FichePaieDTO> fiches = payrollService.genererToutesFichesPaie();
        return ResponseEntity.status(HttpStatus.CREATED).body(fiches);
    }

    @PostMapping("/generer-tous-batch")
    public ResponseEntity<String> genererToutesFichesPaieBatch() {
        log.info("POST /api/paie/generer-tous-batch - Déclenchement du batch de génération");
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLocalDateTime("executionTime", LocalDateTime.now())
                    .toJobParameters();
            
            jobLauncher.run(generationPaieJob, jobParameters);
            
            return ResponseEntity.ok("Job de génération des fiches de paie démarré avec succès");
        } catch (Exception e) {
            log.error("Erreur lors du déclenchement du batch", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors du déclenchement du batch: " + e.getMessage());
        }
    }

    @PutMapping("/{id}/valider")
    public ResponseEntity<FichePaieDTO> validerFichePaie(@PathVariable Long id) {
        log.info("PUT /api/paie/{}/valider - Validation de la fiche de paie", id);
        FichePaieDTO fiche = payrollService.validerFichePaie(id);
        return ResponseEntity.ok(fiche);
    }

    @PutMapping("/{id}/payer")
    public ResponseEntity<FichePaieDTO> marquerPayee(@PathVariable Long id) {
        log.info("PUT /api/paie/{}/payer - Marquage de la fiche comme payée", id);
        FichePaieDTO fiche = payrollService.marquerPayee(id);
        return ResponseEntity.ok(fiche);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerFichePaie(@PathVariable Long id) {
        log.info("DELETE /api/paie/{} - Suppression de la fiche de paie", id);
        payrollService.supprimerFichePaie(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPDF(@PathVariable Long id) {
        log.info("GET /api/paie/{}/pdf - Téléchargement du PDF", id);
        
        try {
            byte[] pdfBytes = payrollService.generatePDF(id);
            
            return ResponseEntity.ok()
                    .header("Content-Type", "application/pdf")
                    .header("Content-Disposition", "attachment; filename=fiche_paie_" + id + ".pdf")
                    .body(pdfBytes);
        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF pour la fiche {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Payroll Service is running");
    }
}
