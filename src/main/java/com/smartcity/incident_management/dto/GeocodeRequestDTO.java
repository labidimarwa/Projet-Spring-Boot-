// GeocodeRequestDTO.java
package com.smartcity.incident_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeocodeRequestDTO {
    private String address;
    private Double latitude;
    private Double longitude;
}