package com.oxynhub.client;

import com.oxynhub.dto.EnderecoCepResponse;
import com.oxynhub.dto.ViaCepResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ViaCepClient {

    private static final Logger log = LoggerFactory.getLogger(ViaCepClient.class);

    private final RestClient viaCepRestClient;

    public ViaCepClient(RestClient viaCepRestClient) {
        this.viaCepRestClient = viaCepRestClient;
    }

    /**
     * Consulta o endereco na API ViaCEP com fallback em caso de erro,
     * timeout ou CEP inexistente para nao bloquear a operacao de chamados.
     */
    public EnderecoCepResponse buscarEnderecoPorCep(String cep) {
        String cepLimpo = cep == null ? "" : cep.replaceAll("\\D", "");
        if (cepLimpo.length() != 8) {
            return EnderecoCepResponse.fallback(cepLimpo, "CEP invalido. Informe exatamente 8 digitos.");
        }

        try {
            ViaCepResponse response = viaCepRestClient.get()
                    .uri("/{cep}/json/", cepLimpo)
                    .retrieve()
                    .body(ViaCepResponse.class);

            if (response == null || Boolean.TRUE.equals(response.erro())) {
                log.warn("ViaCEP nao encontrou o CEP {}", cepLimpo);
                return EnderecoCepResponse.fallback(
                        cepLimpo,
                        "CEP nao encontrado na base do ViaCEP. Preencha o endereco manualmente se necessario."
                );
            }

            String enderecoFormatado = response.formatarEnderecoCompleto();
            if (enderecoFormatado.isBlank()) {
                return EnderecoCepResponse.fallback(
                        cepLimpo,
                        "ViaCEP retornou endereco vazio para o CEP informado."
                );
            }

            return EnderecoCepResponse.sucesso(cepLimpo, enderecoFormatado);
        } catch (RestClientException ex) {
            log.warn("Falha ao consultar ViaCEP para o CEP {}: {}", cepLimpo, ex.getMessage());
            return EnderecoCepResponse.fallback(
                    cepLimpo,
                    "Servico ViaCEP indisponivel no momento. Chamado mantido sem preenchimento automatico de endereco."
            );
        }
    }
}
