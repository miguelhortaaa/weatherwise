------------------------------------------
-- Schema for the database WeatherWise
------------------------------------------

-- Drops para tabelas se existirem

DROP TABLE IF EXISTS Consulta CASCADE;
DROP TABLE IF EXISTS Previsao CASCADE;
DROP TABLE IF EXISTS Localidade CASCADE;

------ Tabela Localidade---
CREATE TABLE Localidade (
    id   INT GENERATED ALWAYS AS IDENTITY,
    nome VARCHAR(50),  --- ex Lisboa, Porto, Faro (pode ser NULL se usar apenas coordenadas)
    latitude NUMERIC(10, 6),  --- latitude em graus decimais
    longitude NUMERIC(10, 6),  --- longitude em graus decimais

    -- Constraints
    CONSTRAINT pk_localidade 
        PRIMARY KEY (id),

    CONSTRAINT uq_localidade_nome
        UNIQUE (nome),
    
    CONSTRAINT uq_localidade_coordenadas
        UNIQUE (latitude, longitude),
    
    CONSTRAINT chk_localidade_id
        CHECK (id > 0),
    
    CONSTRAINT chk_localidade_nome_ou_coordenadas
        CHECK (nome IS NOT NULL OR (latitude IS NOT NULL AND longitude IS NOT NULL)),
    
    CONSTRAINT chk_localidade_latitude
        CHECK (latitude IS NULL OR (latitude >= -90 AND latitude <= 90)),
    
    CONSTRAINT chk_localidade_longitude
        CHECK (longitude IS NULL OR (longitude >= -180 AND longitude <= 180))

);

------ Tabela Previsao---
CREATE TABLE Previsao (
    id            INT GENERATED ALWAYS AS IDENTITY,
    data_dia      DATE NOT NULL,
    condicao      VARCHAR(20) NOT NULL,  --- ex: Sol, Chuva, Nublado
    temperatura   NUMERIC(5,2) NOT NULL,  --- ex: 25 (graus Celsius)
    localidade_id INT NOT NULL,

    -- Constraints
    CONSTRAINT pk_previsao 
        PRIMARY KEY (id),

    CONSTRAINT fk_previsao_localidade
        FOREIGN KEY (localidade_id) REFERENCES Localidade(id)
        ON DELETE CASCADE,
    
    CONSTRAINT chk_previsao_id  
        CHECK (id > 0),

    CONSTRAINT chk_previsao_temperatura
        CHECK (temperatura >= -50 AND temperatura <= 60),

    CONSTRAINT chk_previsao_condicao
        CHECK (condicao IN ('Sol', 'Chuva', 'Nublado', 'Nevão', 'Trovoada', 'Ventoso', 'Nevoeiro')),
    
    CONSTRAINT uq_previsao_localidade_data
        UNIQUE (localidade_id, data_dia)

);


------ Tabela Consulta---
CREATE TABLE Consulta (
    id             INT GENERATED ALWAYS AS IDENTITY,
    autor          VARCHAR(50) NOT NULL,
    data_hora      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    localidade_id  INT NOT NULL,

    --constraints
    CONSTRAINT pk_consulta 
        PRIMARY KEY (id),   

    CONSTRAINT fk_consulta_localidade
        FOREIGN KEY (localidade_id) REFERENCES Localidade(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_consulta_id  
        CHECK (id > 0),

    CONSTRAINT chk_consulta_data_hora
        CHECK (data_hora <= CURRENT_TIMESTAMP)
);