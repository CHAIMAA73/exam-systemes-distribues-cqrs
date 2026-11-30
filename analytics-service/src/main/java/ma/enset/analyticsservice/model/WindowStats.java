package ma.enset.analyticsservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Résultat exposé : statistiques d'une fenêtre [start, end[ de 5 secondes. */
@Data @NoArgsConstructor @AllArgsConstructor
public class WindowStats {
    private long windowStart;
    private long windowEnd;
    private long count;
    private double total;
}
