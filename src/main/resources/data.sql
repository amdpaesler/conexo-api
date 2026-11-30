MERGE INTO usuario (id, nome, cpf, senha_hash, perfil) KEY (id)
VALUES (1, 'Maria Responsável Teste', '52998224725', '$2a$10$5QQ19gZ8ETZFOl1ScIw0ZuFLSWHa1jB6BtfyP0a4/q1/nP4nxg4Ie', 'RESPONSAVEL');

MERGE INTO usuario (id, nome, cpf, senha_hash, perfil) KEY (id)
VALUES (2, 'Administrador Conexo', '11144477735', '$2a$10$2KjW8odfF.vsc.iVl28HJOvt7YMh2R/wly2aOPDvrZUv14bTrOT6O', 'ADMIN');
