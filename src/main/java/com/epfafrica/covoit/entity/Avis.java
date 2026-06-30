package com.epfafrica.covoit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entite bonus : un passager note le conducteur (1 a 5) apres un trajet.
 */
@Entity
@Table(name = "avis")
@Getter
@Setter
@NoArgsConstructor
public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trajet_id", nullable = false)
    private Trajet trajet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur; // le passager qui note

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conducteur_id", nullable = false)
    private Utilisateur conducteur; // le conducteur note

    @Column(nullable = false)
    private int note; // 1 a 5

    private String commentaire;

    @Column(nullable = false)
    private LocalDateTime dateAvis;

    public Avis(Trajet trajet, Utilisateur auteur, Utilisateur conducteur, int note, String commentaire) {
        this.trajet = trajet;
        this.auteur = auteur;
        this.conducteur = conducteur;
        this.note = note;
        this.commentaire = commentaire;
        this.dateAvis = LocalDateTime.now();
    }
}
