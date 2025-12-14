package com.smartcity.incident_management.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminMunicipaliteSimpleDTO {
    private String id;
    private String nomComplet;
    private String email;
    private String matricule;
}