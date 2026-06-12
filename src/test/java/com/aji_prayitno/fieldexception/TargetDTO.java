package com.aji_prayitno.fieldexception;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

public class TargetDTO {
    @JsonProperty("full_name")
    private String fullName;
    
    @JsonProperty("address_info")
    private DetailDTO addressInfo;
    
    private List<String> tags;
}

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
class DetailDTO {
    private int postalCode;
}
