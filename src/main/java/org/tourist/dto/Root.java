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
public class Root{
    public String kind;
    public Url url;
    public Queries queries;
    public Context context;
    public SearchInformation searchInformation;
    public ArrayList<Item> items;
}
