package com.rh.payroll_service.service;

import com.rh.payroll_service.client.EmployeeClient;
import com.rh.payroll_service.dto.EmployeeDTO;
import com.rh.payroll_service.dto.FichePaieDTO;
import com.rh.payroll_service.dto.ElementPaieDTO;
import com.rh.payroll_service.model.FichePaie;
import com.rh.payroll_service.repository.FichePaieRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayrollService {

    private final FichePaieRepository fichePaieRepository;
    private final PayrollCalculationService calculationService;
    private final EmployeeClient employeeClient;
    private final PDFGenerationService pdfGenerationService;

    @Transactional(readOnly = true)
    public List<FichePaieDTO> getAllFichesPaie() {
        log.info("Récupération de toutes les fiches de paie");
        List<FichePaie> fiches = fichePaieRepository.findAll();
        return fiches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FichePaieDTO> getFichesPaieByEmploye(Long employeId) {
        log.info("Récupération des fiches de paie pour l'employé {}", employeId);
        List<FichePaie> fiches = fichePaieRepository.findByEmployeIdOrderByAnneeDescMoisDesc(employeId);
        return fiches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FichePaieDTO getFichePaieById(Long id) {
        log.info("Récupération de la fiche de paie {}", id);
        FichePaie fiche = fichePaieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fiche de paie non trouvée: " + id));
        return convertToDTO(fiche);
    }

    @Transactional(readOnly = true)
    public List<FichePaieDTO> getFichesPaieByPeriode(Integer mois, Integer annee) {
        log.info("Récupération des fiches de paie pour {}/{}", mois, annee);
        List<FichePaie> fiches = fichePaieRepository.findByMoisAndAnnee(mois, annee);
        return fiches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public FichePaieDTO calculerPaie(Long employeId, Integer mois, Integer annee) {
        log.info("Calcul de la paie pour l'employé {} - {}/{}", employeId, mois, annee);

        // Vérifier si une fiche existe déjà
        fichePaieRepository.findByEmployeIdAndMoisAndAnnee(employeId, mois, annee)
                .ifPresent(fiche -> {
                    throw new RuntimeException("Une fiche de paie existe déjà pour cette période");
                });

        FichePaie fichePaie = calculationService.calculerPaie(employeId, mois, annee);
        FichePaie savedFiche = fichePaieRepository.save(fichePaie);
        log.info("Fiche de paie créée avec l'ID {}", savedFiche.getId());

        return convertToDTO(savedFiche);
    }

    @Transactional
    public FichePaieDTO genererFichePaie(Long employeId) {
        LocalDate now = LocalDate.now();
        return calculerPaie(employeId, now.getMonthValue(), now.getYear());
    }

    @Transactional
    public List<FichePaieDTO> genererToutesFichesPaie() {
        log.info("Génération de toutes les fiches de paie");
        LocalDate now = LocalDate.now();
        Integer mois = now.getMonthValue();
        Integer annee = now.getYear();

        List<EmployeeDTO> employees = employeeClient.getEmployeesByStatus("Actif");
        log.info("Génération de {} fiches de paie pour {}/{}", employees.size(), mois, annee);

        return employees.stream()
                .map(employee -> {
                    try {
                        // Vérifier si la fiche existe déjà
                        if (fichePaieRepository.findByEmployeIdAndMoisAndAnnee(
                                employee.getId(), mois, annee).isPresent()) {
                            log.warn("Fiche de paie déjà existante pour l'employé {}", employee.getId());
                            return null;
                        }
                        return calculerPaie(employee.getId(), mois, annee);
                    } catch (Exception e) {
                        log.error("Erreur lors de la génération de la paie pour l'employé {}: {}",
                                employee.getId(), e.getMessage());
                        return null;
                    }
                })
                .filter(fiche -> fiche != null)
                .collect(Collectors.toList());
    }

    @Transactional
    public FichePaieDTO validerFichePaie(Long id) {
        log.info("Validation de la fiche de paie {}", id);
        FichePaie fiche = fichePaieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fiche de paie non trouvée: " + id));

        if (fiche.getStatut() == FichePaie.StatutPaie.VALIDEE) {
            throw new RuntimeException("La fiche de paie est déjà validée");
        }

        fiche.setStatut(FichePaie.StatutPaie.VALIDEE);
        FichePaie savedFiche = fichePaieRepository.save(fiche);
        log.info("Fiche de paie {} validée", id);

        return convertToDTO(savedFiche);
    }

    @Transactional
    public FichePaieDTO marquerPayee(Long id) {
        log.info("Marquage de la fiche de paie {} comme payée", id);
        FichePaie fiche = fichePaieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fiche de paie non trouvée: " + id));

        if (fiche.getStatut() != FichePaie.StatutPaie.VALIDEE) {
            throw new RuntimeException("La fiche de paie doit être validée avant d'être marquée comme payée");
        }

        fiche.setStatut(FichePaie.StatutPaie.PAYEE);
        FichePaie savedFiche = fichePaieRepository.save(fiche);
        log.info("Fiche de paie {} marquée comme payée", id);

        return convertToDTO(savedFiche);
    }

    @Transactional
    public void supprimerFichePaie(Long id) {
        log.info("Suppression de la fiche de paie {}", id);
        FichePaie fiche = fichePaieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fiche de paie non trouvée: " + id));

        if (fiche.getStatut() == FichePaie.StatutPaie.PAYEE) {
            throw new RuntimeException("Impossible de supprimer une fiche de paie déjà payée");
        }

        fichePaieRepository.delete(fiche);
        log.info("Fiche de paie {} supprimée", id);
    }

    private FichePaieDTO convertToDTO(FichePaie fiche) {
        FichePaieDTO dto = new FichePaieDTO();
        dto.setId(fiche.getId());
        dto.setEmployeId(fiche.getEmployeId());
        dto.setMois(fiche.getMois());
        dto.setAnnee(fiche.getAnnee());
        dto.setSalaireBase(fiche.getSalaireBase());
        dto.setPrimes(fiche.getPrimes());
        dto.setDeductions(fiche.getDeductions());
        dto.setSalaireBrut(fiche.getSalaireBrut());
        dto.setSalaireNet(fiche.getSalaireNet());
        dto.setDatePaiement(fiche.getDatePaiement());
        dto.setStatut(fiche.getStatut());
        dto.setCotisationCNSS(fiche.getCotisationCNSS());
        dto.setCotisationAMO(fiche.getCotisationAMO());
        dto.setImpotRevenu(fiche.getImpotRevenu());
        dto.setJoursAbsence(fiche.getJoursAbsence());
        dto.setJoursCongeNonPaye(fiche.getJoursCongeNonPaye());

        // Récupérer les informations de l'employé
        try {
            EmployeeDTO employee = employeeClient.getEmployeeById(fiche.getEmployeId());
            if (employee != null) {
                dto.setEmployeNom(employee.getLastName());
                dto.setEmployePrenom(employee.getFirstName());
            }
        } catch (Exception e) {
            log.warn("Impossible de récupérer les infos de l'employé {}: {}",
                    fiche.getEmployeId(), e.getMessage());
        }

        // Convertir les éléments de paie
        List<ElementPaieDTO> elementsDTO = fiche.getElements().stream()
                .map(element -> new ElementPaieDTO(
                        element.getId(),
                        element.getType(),
                        element.getLibelle(),
                        element.getMontant(),
                        element.getDescription()))
                .collect(Collectors.toList());
        dto.setElements(elementsDTO);

        return dto;
    }

    public byte[] generatePDF(Long ficheId) {
        log.info("Génération du PDF pour la fiche de paie {}", ficheId);
        
        FichePaie fiche = fichePaieRepository.findById(ficheId)
                .orElseThrow(() -> new RuntimeException("Fiche de paie non trouvée: " + ficheId));
        
        // Récupérer les informations de l'employé
        EmployeeDTO employee = employeeClient.getEmployeeById(fiche.getEmployeId());
        
        // Générer le PDF avec iText
        return pdfGenerationService.generateFichePaiePDF(fiche, employee);
    }
}
