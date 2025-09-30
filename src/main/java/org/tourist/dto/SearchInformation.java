package org.tourist.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchInformation{
    public double searchTime;
    public String formattedSearchTime;
    public String totalResults;
    public String formattedTotalResults;
}
