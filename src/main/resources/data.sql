------------------------------------------
-- DATA SQL  WeatherWise (inserts para teste e isso)
------------------------------------------

-- Limpeza (para o caso de já termos dados)
TRUNCATE TABLE Consulta RESTART IDENTITY CASCADE;
TRUNCATE TABLE Previsao RESTART IDENTITY CASCADE;
TRUNCATE TABLE Localidade RESTART IDENTITY CASCADE;


-- Localidades

INSERT INTO Localidade (nome, latitude, longitude) VALUES
('Lisboa', 10.000000, 10.000000),
('Porto', 20.000000, 20.000000),
('Coimbra', 30.000000, 30.000000),
('Faro', 40.000000, 40.000000),
('Évora', 50.000000, 50.000000);




-- Inserção de Previsões

-- Lisboa 
INSERT INTO Previsao (data_dia, condicao, temperatura, localidade_id) VALUES
('2025-10-10', 'Sol', 26.5, 1),
('2025-10-11', 'Nublado', 22.3, 1),
('2025-10-12', 'Chuva', 19.8, 1),
('2025-10-13', 'Sol', 28.0, 1),
('2025-10-14', 'Sol', 27.6, 1),
('2025-10-15', 'Nevoeiro', 20.0, 1);


-- Porto 
INSERT INTO Previsao (data_dia, condicao, temperatura, localidade_id) VALUES
('2025-10-10', 'Chuva', 18.5, 2),
('2025-10-11', 'Chuva', 19.0, 2),
('2025-10-12', 'Nublado', 20.1, 2),
('2025-10-13', 'Ventoso', 17.8, 2),
('2025-10-14', 'Sol', 22.5, 2),
('2025-10-15', 'Sol', 23.0, 2);


-- Coimbra 
INSERT INTO Previsao (data_dia, condicao, temperatura, localidade_id) VALUES
('2025-10-10', 'Sol', 25.0, 3),
('2025-10-11', 'Sol', 25.8, 3),
('2025-10-12', 'Sol', 26.1, 3),
('2025-10-13', 'Chuva', 20.7, 3),
('2025-10-14', 'Trovoada', 27.0, 3),
('2025-10-15', 'Nublado', 21.5, 3);

-- Faro 
INSERT INTO Previsao (data_dia, condicao, temperatura, localidade_id) VALUES
('2025-10-10', 'Sol', 30.0, 4),
('2025-10-11', 'Sol', 31.0, 4),
('2025-10-12', 'Sol', 32.2, 4),
('2025-10-13', 'Sol', 33.1, 4),
('2025-10-14', 'Sol', 34.5, 4),
('2025-10-15', 'Nublado', 28.0, 4);

-- Évora 
INSERT INTO Previsao (data_dia, condicao, temperatura, localidade_id) VALUES
('2025-10-10', 'Chuva', 19.0, 5),
('2025-10-11', 'Chuva', 18.5, 5),
('2025-10-12', 'Trovoada', 17.9, 5),
('2025-10-13', 'Chuva', 19.2, 5),
('2025-10-14', 'Nublado', 21.0, 5),
('2025-10-15', 'Sol', 24.0, 5);




--  Consultas

INSERT INTO Consulta (autor, data_hora, localidade_id) VALUES
('Ana Silva', '2025-10-14 09:00:00', 1),
('Carlos Mendes', '2025-10-14 09:15:00', 2),
('Joana Lopes', '2025-10-14 10:00:00', 3),
('Ana Silva', '2025-10-14 11:00:00', 1),
('Rui Ferreira', '2025-10-14 11:30:00', 4),
('Carlos Mendes', '2025-10-14 12:00:00', 2),
('Inês Matos', '2025-10-14 13:00:00', 5),
('Ana Silva', '2025-10-14 13:30:00', 1),
('Joana Lopes', '2025-10-14 14:00:00', 3),
('Carlos Mendes', '2025-10-14 15:00:00', 2),
('Rui Ferreira', '2025-10-14 15:30:00', 4),
('Inês Matos', '2025-10-14 16:00:00', 5),
('Pedro Pedro', '2025-10-15 07:00:00', 1);


