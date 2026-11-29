CREATE SCHEMA IF NOT EXISTS comum;
CREATE SCHEMA IF NOT EXISTS gerencia;
CREATE SCHEMA IF NOT EXISTS confirmacao;

INSERT INTO comum.tb_papeis (descricao_papel) values ('CLIENTE');
INSERT INTO comum.tb_papeis (descricao_papel) values ('BARBEIRO');
INSERT INTO comum.tb_papeis (descricao_papel) values ('ADMIN');

INSERT INTO gerencia.tb_categorias(nome, descricao) values ('Cabelo', 'Categoria de cabelos masculinos');
INSERT INTO gerencia.tb_categorias(nome, descricao) values ('Barba', 'Categoria de ajustes de barba');