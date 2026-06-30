package com.epfafrica.covoit.config;

import com.epfafrica.covoit.entity.Role;
import com.epfafrica.covoit.entity.Trajet;
import com.epfafrica.covoit.entity.Utilisateur;
import com.epfafrica.covoit.repository.TrajetRepository;
import com.epfafrica.covoit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Jeu de donnees de depart : 1 ADMIN, 2 ETUDIANT, quelques trajets,
 * pour que le correcteur puisse tester l'API immediatement.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final TrajetRepository trajetRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            log.info("Donnees deja presentes, initialisation ignoree.");
            return;
        }

        Utilisateur admin = new Utilisateur(
                "admin", passwordEncoder.encode("Admin123!"),
                "Diop", "Aminata", "admin@campuscovoit.sn", Role.ADMIN);

        Utilisateur awa = new Utilisateur(
                "awa", passwordEncoder.encode("Etudiant123!"),
                "Sarr", "Awa", "awa.sarr@epfafrica.sn", Role.ETUDIANT);

        Utilisateur cheikh = new Utilisateur(
                "cheikh", passwordEncoder.encode("Etudiant123!"),
                "Ndiaye", "Cheikh", "cheikh.ndiaye@epfafrica.sn", Role.ETUDIANT);

        Utilisateur bineta = new Utilisateur(
                "bineta", passwordEncoder.encode("Etudiant123!"),
                "Fall", "Bineta", "bineta.fall@epfafrica.sn", Role.ETUDIANT);

        utilisateurRepository.save(admin);
        utilisateurRepository.save(awa);
        utilisateurRepository.save(cheikh);
        utilisateurRepository.save(bineta);

        Trajet t1 = new Trajet("Dakar", "Thies", LocalDateTime.now().plusDays(1).withHour(8).withMinute(0),
                3, 1500, awa);
        Trajet t2 = new Trajet("Dakar", "Saint-Louis", LocalDateTime.now().plusDays(2).withHour(7).withMinute(30),
                4, 3000, cheikh);
        Trajet t3 = new Trajet("Thies", "Dakar", LocalDateTime.now().plusDays(1).withHour(18).withMinute(0),
                2, 1500, awa);

        trajetRepository.save(t1);
        trajetRepository.save(t2);
        trajetRepository.save(t3);

        log.info("Donnees de demarrage creees : 1 ADMIN, 3 ETUDIANT, 3 trajets.");
        log.info("Comptes de test -> admin/Admin123! | awa/Etudiant123! | cheikh/Etudiant123! | bineta/Etudiant123!");
    }
}
