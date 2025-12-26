package com.rh.payroll_service.service;

import com.rh.payroll_service.client.EmployeeClient;
import com.rh.payroll_service.client.LeaveClient;
import com.rh.payroll_service.config.PayrollConfig;
import com.rh.payroll_service.dto.EmployeeDTO;
import com.rh.payroll_service.dto.LeaveDTO;
import com.rh.payroll_service.model.ElementPaie;
import com.rh.payroll_service.model.FichePaie;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PayrollCalculationService {

        private final EmployeeClient employeeClient;
        private final LeaveClient leaveClient;
        private final PayrollConfig payrollConfig;
        private final com.rh.payroll_service.repository.ElementVariableRepository elementVariableRepository;

        public FichePaie calculerPaie(Long employeId, Integer mois, Integer annee) {
                log.info("Calcul de la paie pour l'employé {} - {}/{}", employeId, mois, annee);

                // Récupérer les informations de l'employé
                EmployeeDTO employee = employeeClient.getEmployeeById(employeId);
                if (employee == null) {
                        throw new RuntimeException("Employé non trouvé: " + employeId);
                }

                // ✅ VALIDATION : Vérifier que le salaire n'est pas null
                BigDecimal salaireBase = employee.getSalary();
                if (salaireBase == null) {
                        throw new IllegalArgumentException(
                                        String.format("Le salaire de l'employé %d est null. Impossible de générer la paie.",
                                                        employeId));
                }
                if (salaireBase.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException(
                                        String.format("Le salaire de l'employé %d doit être positif (valeur actuelle: %s)",
                                                        employeId,
                                                        salaireBase));
                }

                // Récupérer les congés de la période
                List<LeaveDTO> leaves = leaveClient.getLeavesByPeriod(employeId, mois, annee);

                // Récupérer les éléments variables (primes et retenues manuelles)
                List<com.rh.payroll_service.model.ElementVariable> variables = elementVariableRepository
                                .findByEmployeIdAndMoisAndAnnee(employeId, mois, annee);

                // Créer la fiche de paie
                FichePaie fichePaie = new FichePaie();
                fichePaie.setEmployeId(employeId);
                fichePaie.setMois(mois);
                fichePaie.setAnnee(annee);
                fichePaie.setSalaireBase(salaireBase);
                fichePaie.setDatePaiement(LocalDate.of(annee, mois, YearMonth.of(annee, mois).lengthOfMonth()));

                // Calculer les jours d'absence et congés non payés
                int joursAbsence = calculerJoursAbsence(leaves);
                int joursCongeNonPaye = calculerJoursCongeNonPaye(leaves);
                fichePaie.setJoursAbsence(joursAbsence);
                fichePaie.setJoursCongeNonPaye(joursCongeNonPaye);

                // Calculer les déductions pour absences
                BigDecimal deductionAbsences = calculerDeductionAbsences(
                                salaireBase,
                                joursAbsence + joursCongeNonPaye,
                                YearMonth.of(annee, mois).lengthOfMonth());

                // ✅ SÉCURISATION : Garantir que primes et déductions ne sont jamais null
                // Calcul des primes variables
                BigDecimal primesVariables = variables.stream()
                                .filter(v -> v.getType() == com.rh.payroll_service.model.ElementVariable.TypeVariable.PRIME)
                                .map(com.rh.payroll_service.model.ElementVariable::getMontant)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal primes = (fichePaie.getPrimes() != null ? fichePaie.getPrimes() : BigDecimal.ZERO)
                                .add(primesVariables);
                fichePaie.setPrimes(primes);

                // Calculer le salaire brut
                BigDecimal salaireBrut = salaireBase
                                .add(primes)
                                .subtract(deductionAbsences);
                fichePaie.setSalaireBrut(salaireBrut);

                // Calculer les cotisations sociales
                BigDecimal cotisationCNSS = calculerCotisationCNSS(salaireBrut);
                BigDecimal cotisationAMO = calculerCotisationAMO(salaireBrut);
                fichePaie.setCotisationCNSS(cotisationCNSS);
                fichePaie.setCotisationAMO(cotisationAMO);

                // Calculer l'impôt sur le revenu
                BigDecimal impotRevenu = calculerImpotRevenu(salaireBrut);
                fichePaie.setImpotRevenu(impotRevenu);

                // ✅ SÉCURISATION : Garantir que les déductions existantes ne sont pas null
                // Calcul des déductions variables (retenues manuelles)
                BigDecimal deductionsVariables = variables.stream()
                                .filter(v -> v.getType() == com.rh.payroll_service.model.ElementVariable.TypeVariable.RETENUE)
                                .map(com.rh.payroll_service.model.ElementVariable::getMontant)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal deductionsExistantes = (fichePaie.getDeductions() != null ? fichePaie.getDeductions()
                                : BigDecimal.ZERO)
                                .add(deductionsVariables);
                fichePaie.setDeductions(deductionsExistantes);

                // Calculer les déductions totales
                BigDecimal deductionsTotal = cotisationCNSS
                                .add(cotisationAMO)
                                .add(impotRevenu)
                                .add(deductionsExistantes)
                                .add(deductionAbsences);
                fichePaie.setDeductions(deductionsTotal); // Mise à jour avec le total complet

                // Calculer le salaire net
                BigDecimal salaireNet = salaireBrut.subtract(deductionsTotal);
                fichePaie.setSalaireNet(salaireNet);

                // Ajouter les éléments de paie détaillés
                ajouterElementsPaie(fichePaie, cotisationCNSS, cotisationAMO, impotRevenu, deductionAbsences);

                log.info("Paie calculée - Brut: {}, Net: {}", salaireBrut, salaireNet);
                return fichePaie;
        }

        private int calculerJoursAbsence(List<LeaveDTO> leaves) {
                return leaves.stream()
                                .filter(leave -> "APPROVED".equals(leave.getStatus()))
                                .filter(leave -> Boolean.FALSE.equals(leave.getIsPaid()))
                                .mapToInt(leave -> leave.getDuration() != null ? leave.getDuration() : 0)
                                .sum();
        }

        private int calculerJoursCongeNonPaye(List<LeaveDTO> leaves) {
                return leaves.stream()
                                .filter(leave -> "APPROVED".equals(leave.getStatus()))
                                .filter(leave -> "UNPAID".equals(leave.getLeaveType()))
                                .mapToInt(leave -> leave.getDuration() != null ? leave.getDuration() : 0)
                                .sum();
        }

        private BigDecimal calculerDeductionAbsences(BigDecimal salaireBase, int joursAbsence, int joursOuvrablesMois) {
                if (joursAbsence == 0) {
                        return BigDecimal.ZERO;
                }

                // ✅ SÉCURISATION : Vérifier que salaireBase n'est pas null
                if (salaireBase == null) {
                        log.warn("Salaire de base null lors du calcul des déductions d'absences");
                        return BigDecimal.ZERO;
                }

                BigDecimal tauxJournalier = salaireBase.divide(
                                BigDecimal.valueOf(joursOuvrablesMois),
                                2,
                                RoundingMode.HALF_UP);
                return tauxJournalier.multiply(BigDecimal.valueOf(joursAbsence));
        }

        private BigDecimal calculerCotisationCNSS(BigDecimal salaireBrut) {
                return salaireBrut.multiply(payrollConfig.getCnssRate())
                                .setScale(2, RoundingMode.HALF_UP);
        }

        private BigDecimal calculerCotisationAMO(BigDecimal salaireBrut) {
                return salaireBrut.multiply(payrollConfig.getAmoRate())
                                .setScale(2, RoundingMode.HALF_UP);
        }

        private BigDecimal calculerImpotRevenu(BigDecimal salaireBrut) {
                BigDecimal ir = BigDecimal.ZERO;
                BigDecimal revenuImposable = salaireBrut;

                // Barème progressif de l'IR au Maroc
                if (revenuImposable.compareTo(payrollConfig.getIrBareme1()) <= 0) {
                        ir = BigDecimal.ZERO;
                } else if (revenuImposable.compareTo(payrollConfig.getIrBareme2()) <= 0) {
                        ir = revenuImposable.subtract(payrollConfig.getIrBareme1())
                                        .multiply(payrollConfig.getIrTaux2());
                } else if (revenuImposable.compareTo(payrollConfig.getIrBareme3()) <= 0) {
                        ir = payrollConfig.getIrBareme2().subtract(payrollConfig.getIrBareme1())
                                        .multiply(payrollConfig.getIrTaux2())
                                        .add(revenuImposable.subtract(payrollConfig.getIrBareme2())
                                                        .multiply(payrollConfig.getIrTaux3()));
                } else if (revenuImposable.compareTo(payrollConfig.getIrBareme4()) <= 0) {
                        ir = payrollConfig.getIrBareme2().subtract(payrollConfig.getIrBareme1())
                                        .multiply(payrollConfig.getIrTaux2())
                                        .add(payrollConfig.getIrBareme3().subtract(payrollConfig.getIrBareme2())
                                                        .multiply(payrollConfig.getIrTaux3()))
                                        .add(revenuImposable.subtract(payrollConfig.getIrBareme3())
                                                        .multiply(payrollConfig.getIrTaux4()));
                } else if (revenuImposable.compareTo(payrollConfig.getIrBareme5()) <= 0) {
                        ir = payrollConfig.getIrBareme2().subtract(payrollConfig.getIrBareme1())
                                        .multiply(payrollConfig.getIrTaux2())
                                        .add(payrollConfig.getIrBareme3().subtract(payrollConfig.getIrBareme2())
                                                        .multiply(payrollConfig.getIrTaux3()))
                                        .add(payrollConfig.getIrBareme4().subtract(payrollConfig.getIrBareme3())
                                                        .multiply(payrollConfig.getIrTaux4()))
                                        .add(revenuImposable.subtract(payrollConfig.getIrBareme4())
                                                        .multiply(payrollConfig.getIrTaux5()));
                } else {
                        ir = payrollConfig.getIrBareme2().subtract(payrollConfig.getIrBareme1())
                                        .multiply(payrollConfig.getIrTaux2())
                                        .add(payrollConfig.getIrBareme3().subtract(payrollConfig.getIrBareme2())
                                                        .multiply(payrollConfig.getIrTaux3()))
                                        .add(payrollConfig.getIrBareme4().subtract(payrollConfig.getIrBareme3())
                                                        .multiply(payrollConfig.getIrTaux4()))
                                        .add(payrollConfig.getIrBareme5().subtract(payrollConfig.getIrBareme4())
                                                        .multiply(payrollConfig.getIrTaux5()))
                                        .add(revenuImposable.subtract(payrollConfig.getIrBareme5())
                                                        .multiply(payrollConfig.getIrTaux6()));
                }

                return ir.setScale(2, RoundingMode.HALF_UP);
        }

        private void ajouterElementsPaie(FichePaie fichePaie, BigDecimal cnss, BigDecimal amo,
                        BigDecimal ir, BigDecimal deductionAbsences) {
                if (cnss.compareTo(BigDecimal.ZERO) > 0) {
                        ElementPaie elementCNSS = new ElementPaie();
                        elementCNSS.setType(ElementPaie.TypeElement.RETENUE);
                        elementCNSS.setLibelle("Cotisation CNSS");
                        elementCNSS.setMontant(cnss);
                        elementCNSS.setDescription(
                                        "Cotisation CNSS - "
                                                        + payrollConfig.getCnssRate().multiply(BigDecimal.valueOf(100))
                                                        + "%");
                        fichePaie.addElement(elementCNSS);
                }

                if (amo.compareTo(BigDecimal.ZERO) > 0) {
                        ElementPaie elementAMO = new ElementPaie();
                        elementAMO.setType(ElementPaie.TypeElement.RETENUE);
                        elementAMO.setLibelle("Cotisation AMO");
                        elementAMO.setMontant(amo);
                        elementAMO.setDescription("Assurance Maladie Obligatoire - "
                                        + payrollConfig.getAmoRate().multiply(BigDecimal.valueOf(100)) + "%");
                        fichePaie.addElement(elementAMO);
                }

                if (ir.compareTo(BigDecimal.ZERO) > 0) {
                        ElementPaie elementIR = new ElementPaie();
                        elementIR.setType(ElementPaie.TypeElement.RETENUE);
                        elementIR.setLibelle("Impôt sur le Revenu");
                        elementIR.setMontant(ir);
                        elementIR.setDescription("IR selon barème progressif");
                        fichePaie.addElement(elementIR);
                }

                if (deductionAbsences.compareTo(BigDecimal.ZERO) > 0) {
                        ElementPaie elementAbsence = new ElementPaie();
                        elementAbsence.setType(ElementPaie.TypeElement.RETENUE);
                        elementAbsence.setLibelle("Déduction absences");
                        elementAbsence.setMontant(deductionAbsences);
                        elementAbsence.setDescription(
                                        "Déduction pour " + fichePaie.getJoursAbsence() + " jours d'absence");
                        fichePaie.addElement(elementAbsence);
                }
        }
}
