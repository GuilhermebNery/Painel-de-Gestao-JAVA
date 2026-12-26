package com.oxynhub.dto;

public record EnderecoCepResponse(
        String cep,
        String enderecoCompleto,
        boolean encontrado,
        String aviso
) {
    public static EnderecoCepResponse sucesso(String cep, String enderecoCompleto) {
        return new EnderecoCepResponse(cep, enderecoCompleto, true, null);
    }

    public static EnderecoCepResponse fallback(String cep, String aviso) {
        return new EnderecoCepResponse(cep, null, false, aviso);
    }
}
