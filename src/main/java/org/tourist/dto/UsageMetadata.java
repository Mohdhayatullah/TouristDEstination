package org.tourist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsageMetadata{
    public int promptTokenCount;
    public int candidatesTokenCount;
    public int totalTokenCount;
    public ArrayList<PromptTokensDetail> promptTokensDetails;
    public ArrayList<CandidatesTokensDetail> candidatesTokensDetails;
}
