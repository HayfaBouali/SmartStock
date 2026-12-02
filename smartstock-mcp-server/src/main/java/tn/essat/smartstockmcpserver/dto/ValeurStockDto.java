package tn.essat.smartstockmcpserver.dto;

import java.util.Map;

public record ValeurStockDto(
        double valeurTotale,
        Map<String, Double> valeurParCategorie) {
}