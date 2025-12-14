package com.smartcity.incident_management.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "details_municipalite")
public class DetailMunicipalite {

    @Id
    private String id; // PAS de @GeneratedValue !!

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = false)
    private String email;

    @OneToOne
    @MapsId
    @JoinColumn(name = "municipalite_id")
    private Municipalite municipalite;
}
