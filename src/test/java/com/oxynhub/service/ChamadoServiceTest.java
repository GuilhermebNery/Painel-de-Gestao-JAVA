package com.oxynhub.service;

import com.oxynhub.client.ViaCepClient;
import com.oxynhub.dto.ChamadoCreateRequest;
import com.oxynhub.dto.ChamadoResponse;
import com.oxynhub.dto.ChamadoStatusUpdateRequest;
import com.oxynhub.dto.EnderecoCepResponse;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

    @Mock
    private ChamadoRepository chamadoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private HistoricoStatusRepository historicoStatusRepository;

    @Mock
    private ViaCepClient viaCepClient;

    @InjectMocks
    private ChamadoService chamadoService;

    @Test
    void deveCriarChamadoComSucessoEGerarHistoricoInicial() {
        Categoria categoria = new Categoria(1L, "Infraestrutura", "Redes e servidores");
        Usuario responsavel = new Usuario(2L, "Carlos Mendes", "carlos@oxynhub.com", "Engenheiro", true);

        ChamadoCreateRequest request = new ChamadoCreateRequest(
                "Queda de VPN",
                "Sem acesso ao ambiente interno",
                PrioridadeChamado.ALTA,
                "01310-100",
                null,
                1L,
                2L
        );

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(responsavel));
        when(viaCepClient.buscarEnderecoPorCep("01310100"))
                .thenReturn(EnderecoCepResponse.sucesso("01310100", "Avenida Paulista, Bela Vista, Sao Paulo - SP"));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(invocation -> {
            Chamado c = invocation.getArgument(0);
            c.setId(10L);
            return c;
        });

        ChamadoResponse response = chamadoService.criar(request);

        assertNotNull(response);
        assertEquals(10L, response.id());
        assertEquals(StatusChamado.ABERTO, response.status());
        assertEquals("Avenida Paulista, Bela Vista, Sao Paulo - SP", response.enderecoCompleto());
        assertNull(response.avisoIntegracao());

        ArgumentCaptor<HistoricoStatus> historicoCaptor = ArgumentCaptor.forClass(HistoricoStatus.class);
        verify(historicoStatusRepository).save(historicoCaptor.capture());
        assertNull(historicoCaptor.getValue().getStatusAnterior());
        assertEquals(StatusChamado.ABERTO, historicoCaptor.getValue().getStatusNovo());
    }

    @Test
    void deveAlterarStatusComSucessoESalvarHistorico() {
        Chamado chamado = new Chamado();
        chamado.setId(5L);
        chamado.setTitulo("Erro no relatorio");
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setPrioridade(PrioridadeChamado.MEDIA);

        when(chamadoRepository.findById(5L)).thenReturn(Optional.of(chamado));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChamadoStatusUpdateRequest request = new ChamadoStatusUpdateRequest(
                StatusChamado.EM_ANDAMENTO,
                "Iniciando investigacao do problema."
        );

        ChamadoResponse response = chamadoService.alterarStatus(5L, request);

        assertEquals(StatusChamado.EM_ANDAMENTO, response.status());

        ArgumentCaptor<HistoricoStatus> historicoCaptor = ArgumentCaptor.forClass(HistoricoStatus.class);
        verify(historicoStatusRepository).save(historicoCaptor.capture());
        assertEquals(StatusChamado.ABERTO, historicoCaptor.getValue().getStatusAnterior());
        assertEquals(StatusChamado.EM_ANDAMENTO, historicoCaptor.getValue().getStatusNovo());
        assertEquals("Iniciando investigacao do problema.", historicoCaptor.getValue().getObservacao());
    }

    @Test
    void deveLancarExcecaoAoTentarAlterarStatusDeChamadoConcluido() {
        Chamado chamado = new Chamado();
        chamado.setId(7L);
        chamado.setStatus(StatusChamado.CONCLUIDO);

        when(chamadoRepository.findById(7L)).thenReturn(Optional.of(chamado));

        ChamadoStatusUpdateRequest request = new ChamadoStatusUpdateRequest(
                StatusChamado.EM_ANDAMENTO,
                "Tentativa de reabertura"
        );

        RegraDeNegocioException ex = assertThrows(
                RegraDeNegocioException.class,
                () -> chamadoService.alterarStatus(7L, request)
        );

        assertEquals("Nao e possivel alterar o status de um chamado ja CONCLUIDO.", ex.getMessage());
        verify(chamadoRepository, never()).save(any());
        verify(historicoStatusRepository, never()).save(any());
    }

    @Test
    void deveManterChamadoComAvisoQuandoViaCepFalhar() {
        Categoria categoria = new Categoria(1L, "Infraestrutura", "Redes");
        ChamadoCreateRequest request = new ChamadoCreateRequest(
                "Sem internet na filial",
                "Link principal offline",
                PrioridadeChamado.CRITICA,
                "99999999",
                null,
                1L,
                null
        );

        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(viaCepClient.buscarEnderecoPorCep("99999999"))
                .thenReturn(EnderecoCepResponse.fallback("99999999", "Servico ViaCEP indisponivel."));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(invocation -> {
            Chamado c = invocation.getArgument(0);
            c.setId(15L);
            return c;
        });

        ChamadoResponse response = chamadoService.criar(request);

        assertEquals(15L, response.id());
        assertNull(response.enderecoCompleto());
        assertEquals("Servico ViaCEP indisponivel.", response.avisoIntegracao());
        verify(historicoStatusRepository).save(any(HistoricoStatus.class));
    }
}
