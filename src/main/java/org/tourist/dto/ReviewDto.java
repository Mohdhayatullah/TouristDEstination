package org.tourist.dto;

import org.tourist.entity.Destination;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReviewDto {

    private int rating;

    private String commit;

    private LocalDateTime createdAt;

    private String userName;

    private Long userId;

    private Destination destination;
}
