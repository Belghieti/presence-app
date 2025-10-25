package org.example.presence.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StatistiqueDTO {
    private String userName;
    private int totalPresences;
    private int totalAbsences;
    private int totalRetards;
    private double tauxPresence;
    private LocalDateTime derniereMiseAJour;

}
