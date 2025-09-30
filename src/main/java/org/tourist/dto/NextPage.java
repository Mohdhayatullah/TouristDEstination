package org.tourist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NextPage{
    public String title;
    public String totalResults;
    public String searchTerms;
    public int count;
    public int startIndex;
    public String inputEncoding;
    public String outputEncoding;
    public String safe;
    public String cx;
    public String searchType;
}

