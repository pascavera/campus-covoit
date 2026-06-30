package com.epfafrica.covoit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trajets")
@Getter
@Setter
@NoArgsConstructor
public class Trajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String villeDepart;

    @Column(nullable = false)
    private String villeArrivee;

    @Column(nullable = false)
    private LocalDateTime dateHeureDepart;

    @Column(nullable = false)
    private int placesTotal;

    @Column(nullable = false)
    private int placesDisponibles;

    @Column(nullable = false)
    private double prixParPlace;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutTrajet statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conducteur_id", nullable = false)
    private Utilisateur conducteur;

    @OneToMany(mappedBy = "trajet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reservation> reservations = new ArrayList<>();

    public Trajet(String villeDepart, String villeArrivee, LocalDateTime dateHeureDepart,
                  int placesTotal, double prixParPlace, Utilisateur conducteur) {
        this.villeDepart = villeDepart;
        this.villeArrivee = villeArrivee;
        this.dateHeureDepart = dateHeureDepart;
        this.placesTotal = placesTotal;
        this.placesDisponibles = placesTotal;
        this.prixParPlace = prixParPlace;
        this.conducteur = conducteur;
        this.statut = StatutTrajet.OUVERT;
    }
}
