package com.epfafrica.covoit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Getter
@Setter
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trajet_id", nullable = false)
    private Trajet trajet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passager_id", nullable = false)
    private Utilisateur passager;

    @Column(nullable = false)
    private int nbPlaces;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut;

    @Column(nullable = false)
    private LocalDateTime dateReservation;

    public Reservation(Trajet trajet, Utilisateur passager, int nbPlaces) {
        this.trajet = trajet;
        this.passager = passager;
        this.nbPlaces = nbPlaces;
        this.statut = StatutReservation.CONFIRMEE;
        this.dateReservation = LocalDateTime.now();
    }
}
