-- Dados iniciais de exemplo para o profile H2 em memoria

INSERT INTO usuarios (id, nome, email, cargo, ativo) VALUES
(1, 'Ana Souza', 'ana.souza@oxynhub.com', 'Analista de Suporte N2', true),
(2, 'Carlos Mendes', 'carlos.mendes@oxynhub.com', 'Engenheiro de Infraestrutura', true),
(3, 'Mariana Lima', 'mariana.lima@oxynhub.com', 'Desenvolvedora Backend', true),
(4, 'Rafael Costa', 'rafael.costa@oxynhub.com', 'Coordenador de TI', true);

INSERT INTO categorias (id, nome, descricao) VALUES
(1, 'Infraestrutura', 'Redes, servidores, VPN e acessos corporativos'),
(2, 'Sistemas Internos', 'Bugs, melhorias e integracoes em sistemas da empresa'),
(3, 'Hardware', 'Equipamentos, perifericos e manutencao de estacoes'),
(4, 'Seguranca', 'Permissoes, auditoria e incidentes de seguranca');

INSERT INTO chamados (
    id, titulo, descricao, status, prioridade, cep, endereco_completo, atrasado, data_criacao, data_atualizacao, categoria_id, responsavel_id
) VALUES
(1, 'Instabilidade na VPN corporativa', 'Colaboradores do time financeiro sem acesso ao servidor interno via VPN.', 'EM_ANDAMENTO', 'CRITICA', '01310100', 'Avenida Paulista, Bela Vista, Sao Paulo - SP', false, DATEADD('MINUTE', -20, CURRENT_TIMESTAMP), DATEADD('MINUTE', -12, CURRENT_TIMESTAMP), 1, 2),
(2, 'Erro 500 ao exportar relatorio mensal', 'Modulo de faturamento retorna erro interno ao gerar PDF consolidado.', 'ABERTO', 'ALTA', '04543011', 'Avenida Presidente Juscelino Kubitschek, Vila Nova Conceicao, Sao Paulo - SP', false, DATEADD('MINUTE', -15, CURRENT_TIMESTAMP), DATEADD('MINUTE', -15, CURRENT_TIMESTAMP), 2, 3),
(3, 'Substituicao de notebook da recepcao', 'Equipamento apresentando superaquecimento e desligamento repentino.', 'CONCLUIDO', 'MEDIA', '20040020', 'Avenida Rio Branco, Centro, Rio de Janeiro - RJ', false, DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP), 3, 1),
(4, 'Revisao de permissoes no painel admin', 'Solicitacao de auditoria de acessos para novos analistas.', 'ABERTO', 'BAIXA', '30130000', 'Praca Sete de Setembro, Centro, Belo Horizonte - MG', false, DATEADD('HOUR', -3, CURRENT_TIMESTAMP), DATEADD('HOUR', -3, CURRENT_TIMESTAMP), 4, 4);

INSERT INTO historico_status (id, chamado_id, status_anterior, status_novo, data_alteracao, observacao) VALUES
(1, 1, NULL, 'ABERTO', DATEADD('MINUTE', -20, CURRENT_TIMESTAMP), 'Chamado registrado no sistema.'),
(2, 1, 'ABERTO', 'EM_ANDAMENTO', DATEADD('MINUTE', -12, CURRENT_TIMESTAMP), 'Analise iniciada pela equipe de infraestrutura.'),
(3, 2, NULL, 'ABERTO', DATEADD('MINUTE', -15, CURRENT_TIMESTAMP), 'Chamado registrado no sistema.'),
(4, 3, NULL, 'ABERTO', DATEADD('DAY', -2, CURRENT_TIMESTAMP), 'Chamado registrado no sistema.'),
(5, 3, 'ABERTO', 'CONCLUIDO', DATEADD('DAY', -1, CURRENT_TIMESTAMP), 'Notebook substituido e validado com o usuario.'),
(6, 4, NULL, 'ABERTO', DATEADD('HOUR', -3, CURRENT_TIMESTAMP), 'Chamado registrado no sistema.');
