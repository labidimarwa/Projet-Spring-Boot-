package com.smartcity.incident_management.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MunicipaliteResponseDTO {
    private String id;
    private String nom;
    private String adresse;
    private Double latitude;
    private Double longitude;
    private String telephone;
    private String email;
    private GouvernoratSimpleDTO gouvernorat;
    private AdminMunicipaliteSimpleDTO admin;
    private Integer nombreUtilisateurs;
    private LocalDateTime dateCreation;
}