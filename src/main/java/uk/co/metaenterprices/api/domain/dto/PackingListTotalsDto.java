package uk.co.metaenterprices.api.domain.dto;

public record PackingListTotalsDto (
        String totalOfPacks, 
        String totalGrossWeight, 
        String totalNetWeight) 
{}
