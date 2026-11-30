CREATE TABLE usuario (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL
);

CREATE TABLE nota (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    titulo VARCHAR(200) NOT NULL,
    conteudo TEXT NOT NULL,
    criada_em TIMESTAMPTZ NOT NULL,
    atualizada_em TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_nota_usuario ON nota (usuario_id, atualizada_em DESC);

CREATE TABLE material (
    id BIGSERIAL PRIMARY KEY,
    topico VARCHAR(50) NOT NULL,
    dificuldade VARCHAR(20) NOT NULL,
    conteudo TEXT NOT NULL,
    CONSTRAINT uk_material_topico_dificuldade UNIQUE (topico, dificuldade)
);

CREATE TABLE pergunta (
    id BIGSERIAL PRIMARY KEY,
    topico VARCHAR(50) NOT NULL,
    dificuldade VARCHAR(20) NOT NULL,
    ordem INT NOT NULL,
    enunciado TEXT NOT NULL,
    resposta_correta VARCHAR(1) NOT NULL CHECK (resposta_correta IN ('A', 'B', 'C', 'D')),
    explicacao TEXT NOT NULL,
    CONSTRAINT uk_pergunta_ordem UNIQUE (topico, dificuldade, ordem)
);

CREATE TABLE alternativa (
    id BIGSERIAL PRIMARY KEY,
    pergunta_id BIGINT NOT NULL REFERENCES pergunta (id) ON DELETE CASCADE,
    letra VARCHAR(1) NOT NULL CHECK (letra IN ('A', 'B', 'C', 'D')),
    texto TEXT NOT NULL,
    CONSTRAINT uk_alternativa_letra UNIQUE (pergunta_id, letra)
);

CREATE TABLE resultado_quiz (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    topico VARCHAR(50) NOT NULL,
    dificuldade VARCHAR(20) NOT NULL,
    acertos INT NOT NULL,
    total INT NOT NULL,
    pontos_ganhos INT NOT NULL,
    realizado_em TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_resultado_quiz_usuario ON resultado_quiz (usuario_id, realizado_em DESC);

CREATE TABLE resposta_quiz (
    id BIGSERIAL PRIMARY KEY,
    resultado_id BIGINT NOT NULL REFERENCES resultado_quiz (id) ON DELETE CASCADE,
    pergunta_id BIGINT NOT NULL REFERENCES pergunta (id),
    resposta_dada VARCHAR(1),
    correta BOOLEAN NOT NULL
);
