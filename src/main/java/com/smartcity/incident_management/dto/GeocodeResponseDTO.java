// GeocodeResponseDTO.java
package com.smartcity.incident_management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeocodeResponseDTO {
    private String displayName;
    private Double latitude;
    private Double longitude;
    private String address;
    private String type;
    private String importance;
    private List<String> boundingbox;
}