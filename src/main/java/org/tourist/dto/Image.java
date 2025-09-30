package org.tourist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Image{
    public String contextLink;
    public int height;
    public int width;
    public int byteSize;
    public String thumbnailLink;
    public int thumbnailHeight;
    public int thumbnailWidth;
}
