-- Um registro por dia, com as medições de manhã, tarde e noite. Os dados são da mãe da
-- Camila e não de um usuário: todo mundo com ROLE_MAE vê e edita os mesmos dias.
-- Pressão fica como foi digitada ("13/8", em cmHg, como no caderno das cuidadoras).
create table registros (
    data date not null,
    pa_manha varchar(16),
    fc_manha smallint,
    temperatura_manha numeric(4,2),
    oxigenacao_manha smallint,
    pa_tarde varchar(16),
    fc_tarde smallint,
    temperatura_tarde numeric(4,2),
    oxigenacao_tarde smallint,
    pa_noite varchar(16),
    fc_noite smallint,
    temperatura_noite numeric(4,2),
    oxigenacao_noite smallint,
    -- Número anotado pela cuidadora para o dia inteiro (no sistema antigo, 3 ou 4).
    diurese smallint,
    dejecoes boolean,
    observacoes text,
    -- UTC, como nos demais serviços.
    criado timestamp not null,
    atualizado timestamp not null,
    primary key (data)
);
