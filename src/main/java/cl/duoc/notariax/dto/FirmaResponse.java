package cl.duoc.notariax.dto;

public record FirmaResponse(
        Long id,
        Long tramiteId,
        Boolean firmado,
        String fechaFirma
) {
}
