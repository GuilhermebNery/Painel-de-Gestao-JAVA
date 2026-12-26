package com.oxynhub.dto;

public record ViaCepResponse(
        String cep,
        String logradouro,
        String complemento,
        String bairro,
        String localidade,
        String uf,
        Boolean erro
) {
    public String formatarEnderecoCompleto() {
        StringBuilder sb = new StringBuilder();
        if (logradouro != null && !logradouro.isBlank()) {
            sb.append(logradouro.trim());
        }
        if (bairro != null && !bairro.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(bairro.trim());
        }
        if (localidade != null && !localidade.isBlank()) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(localidade.trim());
        }
        if (uf != null && !uf.isBlank()) {
            if (!sb.isEmpty()) sb.append(" - ");
            sb.append(uf.trim());
        }
        return sb.toString();
    }
}
