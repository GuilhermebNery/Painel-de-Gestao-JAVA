const API_BASE = '/api';

let chartStatusInstance = null;
let chartCategoriaInstance = null;

document.addEventListener('DOMContentLoaded', () => {
    carregarCatalogos();
    atualizarPainel();

    document.getElementById('btnNovoChamado').addEventListener('click', () => abrirModal('modalNovoChamado'));
    document.getElementById('btnAtualizar').addEventListener('click', atualizarPainel);
    document.getElementById('filtroStatus').addEventListener('change', carregarChamados);
    document.getElementById('filtroPrioridade').addEventListener('change', carregarChamados);

    document.getElementById('btnBuscarCep').addEventListener('click', consultarCep);
    document.getElementById('novoCep').addEventListener('blur', () => {
        const cep = document.getElementById('novoCep').value.replace(/\D/g, '');
        if (cep.length === 8) {
            consultarCep();
        }
    });

    document.getElementById('formNovoChamado').addEventListener('submit', criarChamado);
    document.getElementById('formAlterarStatus').addEventListener('submit', confirmarAlteracaoStatus);
});

async function atualizarPainel() {
    await Promise.all([carregarIndicadores(), carregarChamados()]);
}

async function carregarCatalogos() {
    try {
        const [categoriasRes, usuariosRes] = await Promise.all([
            fetch(`${API_BASE}/categorias`),
            fetch(`${API_BASE}/usuarios`)
        ]);

        const categorias = await categoriasRes.json();
        const usuarios = await usuariosRes.json();

        const selectCategoria = document.getElementById('novoCategoria');
        selectCategoria.innerHTML = categorias
            .map(c => `<option value="${c.id}">${escapeHtml(c.nome)}</option>`)
            .join('');

        const selectResponsavel = document.getElementById('novoResponsavel');
        selectResponsavel.innerHTML = '<option value="">Não atribuído</option>' + usuarios
            .map(u => `<option value="${u.id}">${escapeHtml(u.nome)} (${escapeHtml(u.cargo)})</option>`)
            .join('');
    } catch (error) {
        exibirAlerta('Erro ao carregar categorias e responsáveis.', 'erro');
    }
}

async function carregarIndicadores() {
    try {
        const response = await fetch(`${API_BASE}/dashboard/indicadores`);
        const data = await response.json();

        document.getElementById('kpiTotal').textContent = data.totalChamados;
        document.getElementById('kpiEmAndamento').textContent = data.emAndamento;
        document.getElementById('kpiConcluidos').textContent = data.concluidos;
        document.getElementById('kpiAtrasados').textContent = data.atrasados;

        renderizarGraficoStatus(data.porStatus);
        renderizarGraficoCategoria(data.porCategoria);
    } catch (error) {
        exibirAlerta('Não foi possível carregar os indicadores do dashboard.', 'erro');
    }
}

async function carregarChamados() {
    const status = document.getElementById('filtroStatus').value;
    const prioridade = document.getElementById('filtroPrioridade').value;

    const params = new URLSearchParams();
    if (status) params.append('status', status);
    if (prioridade) params.append('prioridade', prioridade);

    const query = params.toString() ? `?${params.toString()}` : '';

    try {
        const response = await fetch(`${API_BASE}/chamados${query}`);
        const chamados = await response.json();
        renderizarTabela(chamados);
    } catch (error) {
        exibirAlerta('Erro ao listar os chamados.', 'erro');
    }
}

function renderizarTabela(chamados) {
    const tbody = document.getElementById('tabelaChamados');

    if (!chamados.length) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="px-6 py-8 text-center text-slate-400">
                    Nenhum chamado encontrado com os filtros selecionados.
                </td>
            </tr>`;
        return;
    }

    tbody.innerHTML = chamados.map(chamado => {
        const badgeAtrasado = chamado.atrasado
            ? '<span class="ml-2 inline-flex items-center px-2 py-0.5 rounded text-xs font-semibold bg-rose-100 text-rose-700">ATRASADO</span>'
            : '';

        const endereco = chamado.enderecoCompleto
            ? `<p class="text-xs text-slate-500 mt-0.5">${escapeHtml(chamado.enderecoCompleto)}${chamado.cep ? ` (CEP ${escapeHtml(chamado.cep)})` : ''}</p>`
            : '';

        const responsavel = chamado.responsavel ? escapeHtml(chamado.responsavel.nome) : '<span class="text-slate-400">Não atribuído</span>';

        return `
            <tr class="hover:bg-slate-50">
                <td class="px-6 py-4 font-medium text-slate-700">#${chamado.id}</td>
                <td class="px-6 py-4">
                    <div class="font-medium text-slate-900">${escapeHtml(chamado.titulo)} ${badgeAtrasado}</div>
                    ${endereco}
                </td>
                <td class="px-6 py-4 text-slate-600">${escapeHtml(chamado.categoria?.nome || '-')}</td>
                <td class="px-6 py-4 text-slate-600">${responsavel}</td>
                <td class="px-6 py-4">${badgePrioridade(chamado.prioridade)}</td>
                <td class="px-6 py-4">${badgeStatus(chamado.status)}</td>
                <td class="px-6 py-4 text-right space-x-2 whitespace-nowrap">
                    <button onclick="abrirModalStatus(${chamado.id}, '${chamado.status}')"
                            class="px-2.5 py-1 text-xs font-medium rounded bg-indigo-50 text-indigo-700 hover:bg-indigo-100">
                        Status
                    </button>
                    <button onclick="verHistorico(${chamado.id})"
                            class="px-2.5 py-1 text-xs font-medium rounded bg-slate-100 text-slate-700 hover:bg-slate-200">
                        Histórico
                    </button>
                    <button onclick="excluirChamado(${chamado.id})"
                            class="px-2.5 py-1 text-xs font-medium rounded bg-rose-50 text-rose-700 hover:bg-rose-100">
                        Excluir
                    </button>
                </td>
            </tr>`;
    }).join('');
}

async function consultarCep() {
    const cepInput = document.getElementById('novoCep').value.replace(/\D/g, '');
    const feedback = document.getElementById('cepFeedback');

    if (cepInput.length !== 8) {
        feedback.textContent = 'Informe um CEP válido com 8 dígitos.';
        feedback.className = 'text-xs text-amber-600';
        feedback.classList.remove('hidden');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/cep/${cepInput}`);
        const data = await response.json();

        if (data.encontrado && data.enderecoCompleto) {
            document.getElementById('novoEndereco').value = data.enderecoCompleto;
            feedback.textContent = 'Endereço preenchido automaticamente via ViaCEP.';
            feedback.className = 'text-xs text-emerald-600';
        } else {
            feedback.textContent = data.aviso || 'CEP não encontrado. Preencha manualmente.';
            feedback.className = 'text-xs text-amber-600';
        }
        feedback.classList.remove('hidden');
    } catch (error) {
        feedback.textContent = 'Falha ao consultar ViaCEP. Você pode preencher o endereço manualmente.';
        feedback.className = 'text-xs text-amber-600';
        feedback.classList.remove('hidden');
    }
}

async function criarChamado(event) {
    event.preventDefault();

    const responsavelId = document.getElementById('novoResponsavel').value;
    const payload = {
        titulo: document.getElementById('novoTitulo').value,
        descricao: document.getElementById('novoDescricao').value,
        prioridade: document.getElementById('novoPrioridade').value,
        categoriaId: Number(document.getElementById('novoCategoria').value),
        responsavelId: responsavelId ? Number(responsavelId) : null,
        cep: document.getElementById('novoCep').value || null,
        enderecoCompleto: document.getElementById('novoEndereco').value || null
    };

    try {
        const response = await fetch(`${API_BASE}/chamados`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        const data = await response.json();
        if (!response.ok) {
            exibirAlerta(data.mensagem || 'Erro ao criar chamado.', 'erro');
            return;
        }

        fecharModal('modalNovoChamado');
        document.getElementById('formNovoChamado').reset();
        document.getElementById('cepFeedback').classList.add('hidden');

        if (data.avisoIntegracao) {
            exibirAlerta(`Chamado criado, com aviso: ${data.avisoIntegracao}`, 'aviso');
        } else {
            exibirAlerta('Chamado criado com sucesso!', 'sucesso');
        }
        atualizarPainel();
    } catch (error) {
        exibirAlerta('Erro de comunicação ao criar chamado.', 'erro');
    }
}

function abrirModalStatus(id, statusAtual) {
    document.getElementById('statusChamadoId').value = id;
    document.getElementById('novoStatusSelect').value = statusAtual;
    document.getElementById('statusObservacao').value = '';
    abrirModal('modalStatus');
}

async function confirmarAlteracaoStatus(event) {
    event.preventDefault();
    const id = document.getElementById('statusChamadoId').value;
    const payload = {
        status: document.getElementById('novoStatusSelect').value,
        observacao: document.getElementById('statusObservacao').value
    };

    try {
        const response = await fetch(`${API_BASE}/chamados/${id}/status`, {
            method: 'PATCH',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        const data = await response.json();
        if (!response.ok) {
            exibirAlerta(data.mensagem || 'Não foi possível alterar o status.', 'erro');
            return;
        }

        fecharModal('modalStatus');
        exibirAlerta(`Status do chamado #${id} atualizado para ${data.status}.`, 'sucesso');
        atualizarPainel();
    } catch (error) {
        exibirAlerta('Erro ao alterar o status do chamado.', 'erro');
    }
}

async function verHistorico(id) {
    try {
        const response = await fetch(`${API_BASE}/chamados/${id}`);
        const chamado = await response.json();

        if (!response.ok) {
            exibirAlerta(chamado.mensagem || 'Chamado não encontrado.', 'erro');
            return;
        }

        document.getElementById('historicoTitulo').textContent = `Histórico — Chamado #${chamado.id}: ${chamado.titulo}`;
        const container = document.getElementById('historicoConteudo');

        if (!chamado.historicoStatus?.length) {
            container.innerHTML = '<p class="text-slate-500">Nenhum registro de histórico encontrado.</p>';
        } else {
            container.innerHTML = chamado.historicoStatus.map(item => `
                <div class="border-l-4 border-indigo-500 bg-slate-50 rounded-r-lg p-3">
                    <div class="flex items-center justify-between text-xs text-slate-500 mb-1">
                        <span>${item.statusAnterior ? `${item.statusAnterior} → ` : 'Criação → '}<strong>${item.statusNovo}</strong></span>
                        <span>${formatarData(item.dataAlteracao)}</span>
                    </div>
                    <p class="text-slate-700">${escapeHtml(item.observacao || '-')}</p>
                </div>
            `).join('');
        }

        abrirModal('modalHistorico');
    } catch (error) {
        exibirAlerta('Erro ao buscar histórico do chamado.', 'erro');
    }
}

async function excluirChamado(id) {
    if (!confirm(`Deseja realmente excluir o chamado #${id}?`)) {
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/chamados/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            const data = await response.json();
            exibirAlerta(data.mensagem || 'Erro ao excluir chamado.', 'erro');
            return;
        }

        exibirAlerta(`Chamado #${id} excluído com sucesso.`, 'sucesso');
        atualizarPainel();
    } catch (error) {
        exibirAlerta('Erro de comunicação ao excluir chamado.', 'erro');
    }
}

function renderizarGraficoStatus(itens) {
    const ctx = document.getElementById('chartStatus');
    if (chartStatusInstance) {
        chartStatusInstance.destroy();
    }

    chartStatusInstance = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels: itens.map(i => i.label),
            datasets: [{
                data: itens.map(i => i.quantidade),
                backgroundColor: ['#3b82f6', '#f59e0b', '#10b981', '#94a3b8']
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { position: 'bottom' } }
        }
    });
}

function renderizarGraficoCategoria(itens) {
    const ctx = document.getElementById('chartCategoria');
    if (chartCategoriaInstance) {
        chartCategoriaInstance.destroy();
    }

    chartCategoriaInstance = new Chart(ctx, {
        type: 'bar',
        data: {
            labels: itens.map(i => i.label),
            datasets: [{
                label: 'Chamados',
                data: itens.map(i => i.quantidade),
                backgroundColor: '#6366f1',
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } }
        }
    });
}

function badgeStatus(status) {
    const cores = {
        ABERTO: 'bg-blue-100 text-blue-800',
        EM_ANDAMENTO: 'bg-amber-100 text-amber-800',
        CONCLUIDO: 'bg-emerald-100 text-emerald-800',
        CANCELADO: 'bg-slate-200 text-slate-700'
    };
    return `<span class="px-2.5 py-1 rounded-full text-xs font-semibold ${cores[status] || 'bg-slate-100'}">${status}</span>`;
}

function badgePrioridade(prioridade) {
    const cores = {
        BAIXA: 'bg-slate-100 text-slate-700',
        MEDIA: 'bg-sky-100 text-sky-800',
        ALTA: 'bg-orange-100 text-orange-800',
        CRITICA: 'bg-rose-100 text-rose-800'
    };
    return `<span class="px-2.5 py-1 rounded-full text-xs font-semibold ${cores[prioridade] || 'bg-slate-100'}">${prioridade}</span>`;
}

function abrirModal(id) {
    document.getElementById(id).classList.remove('hidden');
}

function fecharModal(id) {
    document.getElementById(id).classList.add('hidden');
}

function exibirAlerta(mensagem, tipo) {
    const box = document.getElementById('alertBox');
    const estilos = {
        sucesso: 'bg-emerald-50 text-emerald-800 border-emerald-200',
        aviso: 'bg-amber-50 text-amber-800 border-amber-200',
        erro: 'bg-rose-50 text-rose-800 border-rose-200'
    };
    box.className = `rounded-lg p-4 text-sm font-medium border ${estilos[tipo] || estilos.sucesso}`;
    box.textContent = mensagem;
    box.classList.remove('hidden');
    setTimeout(() => box.classList.add('hidden'), 5000);
}

function formatarData(isoString) {
    if (!isoString) return '-';
    return new Date(isoString).toLocaleString('pt-BR');
}

function escapeHtml(texto) {
    if (!texto) return '';
    return texto
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}
