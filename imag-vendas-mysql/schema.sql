CREATE DATABASE IF NOT EXISTS vendas;
USE vendas;

CREATE TABLE produtos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  preco DECIMAL(12,2) NOT NULL CHECK (preco > 0),
  stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0)
);

CREATE TABLE vendas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  criada_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  estado ENUM('ABERTA','FINALIZADA') NOT NULL DEFAULT 'ABERTA',
  total DECIMAL(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE itens_venda (
  venda_id INT NOT NULL,
  produto_id INT NOT NULL,
  quantidade INT NOT NULL CHECK (quantidade > 0),
  preco_unitario DECIMAL(12,2) NOT NULL DEFAULT 0,
  PRIMARY KEY (venda_id, produto_id),
  FOREIGN KEY (venda_id) REFERENCES vendas(id),
  FOREIGN KEY (produto_id) REFERENCES produtos(id)
);

DELIMITER $$

CREATE TRIGGER antes_inserir_item BEFORE INSERT ON itens_venda
FOR EACH ROW
BEGIN
  DECLARE v_stock INT;
  DECLARE v_preco DECIMAL(12,2);

  IF (SELECT estado FROM vendas WHERE id = NEW.venda_id) <> 'ABERTA' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Venda ja finalizada';
  END IF;

  SELECT stock, preco INTO v_stock, v_preco
  FROM produtos WHERE id = NEW.produto_id FOR UPDATE;

  IF v_stock < NEW.quantidade THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Stock insuficiente';
  END IF;

  SET NEW.preco_unitario = v_preco;
  UPDATE produtos SET stock = stock - NEW.quantidade WHERE id = NEW.produto_id;
END$$

CREATE PROCEDURE finalizar_venda(IN p_venda INT)
BEGIN
  IF NOT EXISTS (SELECT 1 FROM itens_venda WHERE venda_id = p_venda) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Venda sem itens';
  END IF;

  UPDATE vendas
  SET total = (SELECT SUM(quantidade * preco_unitario)
               FROM itens_venda WHERE venda_id = p_venda),
      estado = 'FINALIZADA'
  WHERE id = p_venda AND estado = 'ABERTA';
END$$

DELIMITER ;

-- Exemplo
INSERT INTO produtos (nome, preco, stock) VALUES ('Arroz 1kg', 1200, 50);
INSERT INTO vendas () VALUES ();
INSERT INTO itens_venda (venda_id, produto_id, quantidade) VALUES (1, 1, 3);
CALL finalizar_venda(1);
SELECT * FROM vendas;
SELECT * FROM produtos;
