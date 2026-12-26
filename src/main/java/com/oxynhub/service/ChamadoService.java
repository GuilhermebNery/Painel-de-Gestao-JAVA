package com.oxynhub.service;

import com.oxynhub.client.ViaCepClient;
import com.oxynhub.dto.ChamadoCreateRequest;
import com.oxynhub.dto.ChamadoDetalheResponse;
import com.oxynhub.dto.ChamadoResponse;
import com.oxynhub.dto.ChamadoStatusUpdateRequest;
import com.oxynhub.dto.ChamadoUpdateRequest;
import com.oxynhub.dto.EnderecoCepResponse;
import com.oxynhub.exception.RecursoNaoEncontradoException;
import com.oxynhub.exception.RegraDeNegocioException;
import com.oxynhub.model.Categoria;
import com.oxynhub.model.Chamado;
import com.oxynhub.model.HistoricoStatus;
import com.oxynhub.model.PrioridadeChamado;
import com.oxynhub.model.StatusChamado;
import com.oxynhub.model.Usuario;
import com.oxynhub.repository.CategoriaRepository;
import com.oxynhub.repository.ChamadoRepository;
import com.oxynhub.repository.HistoricoStatusRepository;
import com.oxynhub.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final HistoricoStatusRepository historicoStatusRepository;
    private final ViaCepClient viaCepClient;

    public ChamadoService(
            ChamadoRepository chamadoRepository,
            CategoriaRepository categoriaRepository,
            UsuarioRepository usuarioRepository,
            HistoricoStatusRepository historicoStatusRepository,
            ViaCepClient viaCepClient
    ) {
        this.chamadoRepository = chamadoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
        this.historicoStatusRepository = historicoStatusRepository;
        this.viaCepClient = viaCepClient;
    }

    @Transactional
    public ChamadoResponse criar(ChamadoCreateRequest request) {
        Categoria categoria = buscarCategoria(request.categoriaId());
        Usuario responsavel = buscarResponsavelOpcional(request.responsavelId());

        Chamado chamado = new Chamado();
        chamado.setTitulo(request.titulo().trim());
        chamado.setDescricao(request.descricao().trim());
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setPrioridade(request.prioridade());
        String cepNormalizado = normalizarCep(request.cep());
        chamado.setCep(cepNormalizado);
        String avisoIntegracao = preencherEnderecoViaCep(chamado, cepNormalizado, request.enderecoCompleto());
        chamado.setAtrasado(false);
        chamado.setCategoria(categoria);
        chamado.setResponsavel(responsavel);

        Chamado salvo = chamadoRepository.save(chamado);

        HistoricoStatus historicoInicial = new HistoricoStatus(
                salvo,
                null,
                StatusChamado.ABERTO,
                "Chamado registrado no sistema."
        );
        historicoStatusRepository.save(historicoInicial);

        return ChamadoResponse.fromEntity(salvo, avisoIntegracao);
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponse> listar(StatusChamado status, PrioridadeChamado prioridade) {
        return chamadoRepository.buscarComFiltros(status, prioridade).stream()
                .map(ChamadoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChamadoDetalheResponse buscarPorId(Long id) {
        Chamado chamado = chamadoRepository.findDetalhadoById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado nao encontrado com ID: " + id));
        return ChamadoDetalheResponse.fromEntity(chamado);
    }

    @Transactional
    public ChamadoResponse atualizar(Long id, ChamadoUpdateRequest request) {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado nao encontrado com ID: " + id));

        Categoria categoria = buscarCategoria(request.categoriaId());
        Usuario responsavel = buscarResponsavelOpcional(request.responsavelId());

        chamado.setTitulo(request.titulo().trim());
        chamado.setDescricao(request.descricao().trim());
        chamado.setPrioridade(request.prioridade());
        String cepNormalizado = normalizarCep(request.cep());
        chamado.setCep(cepNormalizado);
        String avisoIntegracao = preencherEnderecoViaCep(chamado, cepNormalizado, request.enderecoCompleto());
        chamado.setCategoria(categoria);
        chamado.setResponsavel(responsavel);

        Chamado atualizado = chamadoRepository.save(chamado);
        return ChamadoResponse.fromEntity(atualizado, avisoIntegracao);
    }

    @Transactional
    public ChamadoResponse alterarStatus(Long id, ChamadoStatusUpdateRequest request) {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado nao encontrado com ID: " + id));

        StatusChamado statusAtual = chamado.getStatus();
        StatusChamado novoStatus = request.status();

        // Impede alteracao de chamados ja finalizados ou cancelados para preservar auditoria e integridade do fluxo
        if (statusAtual == StatusChamado.CONCLUIDO || statusAtual == StatusChamado.CANCELADO) {
            throw new RegraDeNegocioException(
                    "Nao e possivel alterar o status de um chamado ja " + statusAtual + "."
            );
        }

        if (statusAtual == novoStatus) {
            throw new RegraDeNegocioException(
                    "O chamado ja se encontra com o status " + novoStatus + "."
            );
        }

        chamado.setStatus(novoStatus);
        if (novoStatus == StatusChamado.CONCLUIDO || novoStatus == StatusChamado.CANCELADO) {
            chamado.setAtrasado(false);
        }

        Chamado atualizado = chamadoRepository.save(chamado);

        String observacao = (request.observacao() != null && !request.observacao().isBlank())
                ? request.observacao().trim()
                : "Status alterado de " + statusAtual + " para " + novoStatus + ".";

        HistoricoStatus historico = new HistoricoStatus(atualizado, statusAtual, novoStatus, observacao);
        historicoStatusRepository.save(historico);

        return ChamadoResponse.fromEntity(atualizado);
    }

    @Transactional
    public void excluir(Long id) {
        Chamado chamado = chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado nao encontrado com ID: " + id));
        chamadoRepository.delete(chamado);
    }

    private Categoria buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria nao encontrada com ID: " + categoriaId));
    }

    private Usuario buscarResponsavelOpcional(Long responsavelId) {
        if (responsavelId == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findById(responsavelId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario responsavel nao encontrado com ID: " + responsavelId));
        if (!usuario.isAtivo()) {
            throw new RegraDeNegocioException("Nao e possivel atribuir o chamado a um usuario inativo.");
        }
        return usuario;
    }

    private String normalizarCep(String cep) {
        if (cep == null || cep.isBlank()) {
            return null;
        }
        return cep.replaceAll("\\D", "");
    }

    private String preencherEnderecoViaCep(Chamado chamado, String cepNormalizado, String enderecoInformado) {
        if (enderecoInformado != null && !enderecoInformado.isBlank()) {
            chamado.setEnderecoCompleto(enderecoInformado.trim());
            return null;
        }
        if (cepNormalizado == null || viaCepClient == null) {
            chamado.setEnderecoCompleto(null);
            return null;
        }
        EnderecoCepResponse resultado = viaCepClient.buscarEnderecoPorCep(cepNormalizado);
        if (resultado.encontrado()) {
            chamado.setEnderecoCompleto(resultado.enderecoCompleto());
            return null;
        }
        chamado.setEnderecoCompleto(null);
        return resultado.aviso();
    }
}
