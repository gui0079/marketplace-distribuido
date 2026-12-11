-- ============================================================================
-- Dados iniciais de demonstração (execução idempotente via INSERT IGNORE)
-- Senha padrão de TODAS as contas abaixo: 123456
-- Hash BCrypt gerado pelo BCryptPasswordEncoder do Spring Security
-- ============================================================================

-- 1. Categorias predefinidas
INSERT IGNORE INTO categories (id, name) VALUES
(1, 'Eletrônicos'),
(2, 'Informática'),
(3, 'Moda e Acessórios'),
(4, 'Casa e Decoração'),
(5, 'Livros'),
(6, 'Esportes e Lazer'),
(7, 'Brinquedos e Jogos'),
(8, 'Outros');

-- 2. Contas de usuários (3 Clientes + 8 Vendedores) — senha: 123456
INSERT IGNORE INTO users (id, name, email, password_hash, role, created_at) VALUES
(1, 'Ana Cliente', 'clienteana@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'CLIENTE', NOW()),
(2, 'Bruno Comprador', 'clientebruno@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'CLIENTE', NOW()),
(11, 'Cliente Padrão', 'cliente@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'CLIENTE', NOW()),
(3, 'Carlos Tech', 'vendedortech@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW()),
(4, 'Daniela Estilo', 'vendedorestilo@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW()),
(5, 'Eduardo Outlet', 'vendedoroutlet@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW()),
(6, 'Beatriz Livros', 'vendedorlivraria@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW()),
(7, 'Gabriel Sports', 'vendedoresportes@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW()),
(8, 'Helena Moda', 'vendedormoda@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW()),
(9, 'Igor Games', 'vendedorgames@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW()),
(10, 'Juliana Café & Casa', 'vendedorcasa@email.com', '$2a$10$ArCTqnvjfAKA53BLbBNs4ugNH7xUMZ/dwSgq8/kLyPlMFkngip7n.', 'VENDEDOR', NOW());

-- 3. Lojas dos vendedores (8 lojas especializadas)
INSERT IGNORE INTO stores (id, user_id, name, description, created_at) VALUES
(1, 3, 'Tech Store Alpha', 'Eletrônicos, periféricos, hardware e acessórios de informática com envio rápido.', NOW()),
(2, 4, 'Casa & Estilo Beta', 'Decoração, utilidades domésticas, escritório e acessórios do dia a dia.', NOW()),
(3, 5, 'Outlet Express Gama', 'Achados, ponta de estoque, eletrônicos variados e item de teste de falha/DLQ.', NOW()),
(4, 6, 'Livraria Alexandria & Mangás', 'Especializada em ficção científica, fantasia, filosofia, clássicos da literatura e mangás.', NOW()),
(5, 7, 'Arena Esportes & Aventura', 'Equipamentos para academia, corrida, ciclismo, trilhas e esportes ao ar livre.', NOW()),
(6, 8, 'Ateliê Urbano Moda', 'Vestuário casual, jaquetas, calçados, relógios e acessórios selecionados.', NOW()),
(7, 9, 'Pixel & Tabuleiro Games', 'Jogos de tabuleiro modernos, card games, consoles retrô e periféricos gamer.', NOW()),
(8, 10, 'Empório Café & Lar', 'Cafeteiras, moedores, utensílios gourmet e decoração aconchegante para casa.', NOW());

-- 4. Endereços únicos cadastrados
INSERT IGNORE INTO addresses (id, user_id, cep, estado, cidade, bairro, rua, numero, complemento) VALUES
(1, 1, '01310-100', 'SP', 'São Paulo', 'Bela Vista', 'Av. Paulista', '1578', 'Apto 42'),
(2, 2, '13015-002', 'SP', 'Campinas', 'Centro', 'Rua Barão de Jaguara', '850', 'Bloco B'),
(3, 3, '04538-132', 'SP', 'São Paulo', 'Itaim Bibi', 'Av. Brigadeiro Faria Lima', '3477', 'Sala 10'),
(4, 4, '30130-110', 'MG', 'Belo Horizonte', 'Centro', 'Av. Afonso Pena', '1200', ''),
(5, 5, '80020-310', 'PR', 'Curitiba', 'Centro', 'Rua XV de Novembro', '500', 'Loja 3'),
(6, 6, '90010-270', 'RS', 'Porto Alegre', 'Centro Histórico', 'Rua dos Andradas', '1234', 'Sobreloja'),
(7, 7, '88010-001', 'SC', 'Florianópolis', 'Centro', 'Rua Felipe Schmidt', '410', 'Sala 201'),
(8, 8, '22041-001', 'RJ', 'Rio de Janeiro', 'Copacabana', 'Av. Nossa Senhora de Copacabana', '720', 'Loja B'),
(9, 9, '40020-000', 'BA', 'Salvador', 'Comércio', 'Av. Estados Unidos', '315', 'Conj. 4'),
(10, 10, '70040-010', 'DF', 'Brasília', 'Asa Norte', 'CLN 204 Bloco A', '18', 'Térreo'),
(11, 11, '01001-000', 'SP', 'São Paulo', 'Sé', 'Praça da Sé', '100', 'Apto 10');

-- 5. Produtos de demonstração (61 itens distribuídos nas 8 lojas e 8 categorias)
-- Dica: Mouse Gamer RGB (R$ 100) + Luminária de Mesa LED (R$ 80) + Cabo USB-C [FALHA] (R$ 70) = R$ 250
INSERT IGNORE INTO products (id, seller_id, store_id, category_id, name, description, price, stock_quantity, condition_type, status, created_at, updated_at) VALUES
-- Loja 1: Tech Store Alpha (Informática e Eletrônicos)
(1, 3, 1, 2, 'Mouse Gamer RGB', 'Mouse óptico de alta precisão com iluminação RGB e 6 botões programáveis.', 100.00, 10, 'NOVO', 'ATIVO', NOW(), NOW()),
(2, 3, 1, 1, 'Fone Bluetooth Over-Ear', 'Fone sem fio com cancelamento passivo de ruído e bateria de até 24h.', 249.90, 5, 'NOVO', 'ATIVO', NOW(), NOW()),
(3, 3, 1, 2, 'Teclado Mecânico Compacto', 'Teclado 65% switch marrom. Última unidade em estoque (ótimo para testar alerta de estoque zerado).', 320.00, 1, 'NOVO', 'ATIVO', NOW(), NOW()),
(4, 3, 1, 2, 'Monitor 24 Polegadas Full HD', 'Monitor usado em ótimo estado. Cadastrado sem estoque para demonstrar indisponibilidade.', 480.00, 0, 'USADO', 'ATIVO', NOW(), NOW()),
(23, 3, 1, 2, 'SSD NVMe 1TB PCIe 4.0', 'Unidade de estado sólido M.2 com leitura de até 5000 MB/s para notebooks e desktops.', 389.90, 14, 'NOVO', 'ATIVO', NOW(), NOW()),
(24, 3, 1, 2, 'Webcam Full HD 1080p com Microfone', 'Câmera USB plug-and-play com correção automática de luz e tampa de privacidade.', 179.90, 11, 'NOVO', 'ATIVO', NOW(), NOW()),
(25, 3, 1, 1, 'Caixa de Som Bluetooth Portátil', 'Som estéreo de 20W com resistência a respingos IPX6 e autonomia de 12 horas.', 219.00, 9, 'NOVO', 'ATIVO', NOW(), NOW()),
(26, 3, 1, 2, 'Hub USB-C 7 em 1 HDMI 4K', 'Adaptador em alumínio com saída HDMI 4K, 3 portas USB 3.0, leitor SD/microSD e PD 100W.', 145.00, 16, 'NOVO', 'ATIVO', NOW(), NOW()),

-- Loja 2: Casa & Estilo Beta
(5, 4, 2, 4, 'Luminária de Mesa LED', 'Luminária articulada com controle de intensidade e luz branca neutra.', 80.00, 8, 'NOVO', 'ATIVO', NOW(), NOW()),
(7, 4, 2, 6, 'Garrafa Térmica Esportiva 1L', 'Aço inoxidável com parede dupla, mantém bebidas frias por até 18h.', 65.50, 12, 'NOVO', 'ATIVO', NOW(), NOW()),
(8, 4, 2, 3, 'Mochila Casual para Notebook', 'Mochila usada bem conservada com compartimento acolchoado de 15 polegadas.', 55.00, 2, 'USADO', 'ATIVO', NOW(), NOW()),
(27, 4, 2, 4, 'Quadro Decorativo Minimalista 50x70', 'Impressão em papel algodão com moldura em madeira pinus natural e vidro frontal.', 129.90, 7, 'NOVO', 'ATIVO', NOW(), NOW()),
(28, 4, 2, 4, 'Suporte Ergonômico de Alumínio para Notebook', 'Base dobrável com 6 níveis de ajuste de altura e pés antiderrapantes.', 69.90, 18, 'NOVO', 'ATIVO', NOW(), NOW()),

-- Loja 3: Outlet Express Gama
(9, 5, 3, 1, 'Cabo USB-C Reforçado [FALHA]', 'Item com gatilho [FALHA] no nome para demonstrar 3 retries no Worker, envio à DLQ e estorno parcial.', 70.00, 5, 'NOVO', 'ATIVO', NOW(), NOW()),
(10, 5, 3, 7, 'Jogo de Tabuleiro Clássico', 'Jogo de estratégia para 2 a 4 jogadores, edição completa.', 139.90, 4, 'NOVO', 'ATIVO', NOW(), NOW()),
(11, 5, 3, 8, 'Produto Inativo Exemplo', 'Anúncio inativo para demonstrar que não aparece no catálogo público, apenas no painel do vendedor.', 49.90, 10, 'NOVO', 'INATIVO', NOW(), NOW()),
(29, 5, 3, 1, 'Power Bank 10.000mAh Carregamento Rápido', 'Bateria portátil compacta com duas saídas USB-A e uma porta USB-C 20W.', 119.00, 13, 'NOVO', 'ATIVO', NOW(), NOW()),
(30, 5, 3, 8, 'Kit Organizador de Cabos e Viagem', 'Estojo impermeável com divisórias elásticas para carregadores, pen drives e adaptadores.', 44.90, 20, 'NOVO', 'ATIVO', NOW(), NOW()),
(31, 5, 3, 1, 'Kindle 10ª Geração 8GB (Usado)', 'Leitor digital com luz embutida em excelente estado, acompanha cabo USB.', 349.00, 2, 'USADO', 'ATIVO', NOW(), NOW()),

-- Loja 4: Livraria Alexandria & Mangás (Livros e Mangás)
(12, 6, 4, 5, 'Duna (Frank Herbert)', 'Edição capa dura do clássico épico de ficção científica ambientado no planeta deserto Arrakis.', 79.90, 12, 'NOVO', 'ATIVO', NOW(), NOW()),
(13, 6, 4, 5, 'O Senhor dos Anéis — Box Trilogia (J. R. R. Tolkien)', 'Box completo com A Sociedade do Anel, As Duas Torres e O Retorno do Rei em capa dura.', 169.90, 7, 'NOVO', 'ATIVO', NOW(), NOW()),
(14, 6, 4, 5, 'Tokyo Ghoul — Vol. 1 (Sui Ishida)', 'Mangá de fantasia sombria e suspense acompanhando a jornada de Ken Kaneki em Tóquio.', 34.90, 15, 'NOVO', 'ATIVO', NOW(), NOW()),
(15, 6, 4, 5, 'Ajin: Demi-Human — Vol. 1 (Gamon Sakurai)', 'Mangá de ação e ficção científica sobre os imortais conhecidos como Ajin.', 36.90, 9, 'NOVO', 'ATIVO', NOW(), NOW()),
(16, 6, 4, 5, 'Uzumaki — Edição Definitiva (Junji Ito)', 'Obra-prima do horror cósmico japonês em volume único de luxo sobre a cidade assombrada por espirais.', 119.90, 6, 'NOVO', 'ATIVO', NOW(), NOW()),
(17, 6, 4, 5, 'BLAME! — Edição Master Vol. 1 (Tsutomu Nihei)', 'Mangá cyberpunk cult em formato grande com a arquitetura monumental da Megaestrutura.', 94.90, 5, 'NOVO', 'ATIVO', NOW(), NOW()),
(18, 6, 4, 5, 'O Mito de Sísifo (Albert Camus)', 'Ensaio filosófico clássico sobre o absurdo, a liberdade e o sentido da existência.', 54.90, 10, 'NOVO', 'ATIVO', NOW(), NOW()),
(19, 6, 4, 5, 'Legend of the Galactic Heroes — Vol. 1: Dawn (Yoshiki Tanaka)', 'Light novel de ópera espacial estratégica acompanhando Reinhard von Lohengramm e Yang Wen-li.', 89.90, 4, 'NOVO', 'ATIVO', NOW(), NOW()),
(20, 6, 4, 5, 'Crime e Castigo (Fiódor Dostoiévski)', 'Clássico da literatura russa em tradução direta do russo, explorando culpa e redenção em São Petersburgo.', 74.90, 8, 'NOVO', 'ATIVO', NOW(), NOW()),
(21, 6, 4, 5, 'Neuromancer (William Gibson)', 'Romance fundador do gênero cyberpunk acompanhando o hacker Case no ciberespaço.', 59.90, 6, 'USADO', 'ATIVO', NOW(), NOW()),
(22, 6, 4, 5, 'A Constituição da Liberdade (Friedrich A. Hayek)', 'Obra clássica de filosofia política e economia sobre o Estado de Direito e a liberdade individual.', 109.90, 5, 'NOVO', 'ATIVO', NOW(), NOW()),
(32, 6, 4, 5, 'Monster — Edição Kanzenban Vol. 1 (Naoki Urasawa)', 'Thriller psicológico aclamado sobre o neurocirurgião Kenzo Tenma e o misterioso Johan Liebert.', 79.90, 9, 'NOVO', 'ATIVO', NOW(), NOW()),
(33, 6, 4, 5, '20th Century Boys — Edição Definitiva Vol. 1 (Naoki Urasawa)', 'Mistério e conspiração envolvendo um grupo de amigos e o enigmático líder conhecido como Amigo.', 84.90, 7, 'NOVO', 'ATIVO', NOW(), NOW()),
(34, 6, 4, 5, 'Fundação — Trilogia (Isaac Asimov)', 'A ascensão e queda do Império Galáctico guiada pela psico-história de Hari Seldon.', 139.00, 6, 'NOVO', 'ATIVO', NOW(), NOW()),
(35, 6, 4, 5, 'Houseki no Kuni (Terra das Gemas) — Vol. 1 (Haruko Ichikawa)', 'Fantasia existencial sobre seres cristalinos imortais que enfrentam os misteriosos Lunarianos.', 39.90, 10, 'NOVO', 'ATIVO', NOW(), NOW()),
(57, 6, 4, 5, 'Meridiano de Sangue (Cormac McCarthy)', 'Romance sombrio e filosófico ambientado na fronteira entre EUA e México no século XIX.', 84.90, 6, 'NOVO', 'ATIVO', NOW(), NOW()),
(58, 6, 4, 5, 'A Guerra dos Tronos — Vol. 1 (George R. R. Martin)', 'Primeiro volume de As Crônicas de Gelo e Fogo, marcado por intriga política e fantasia medieval.', 74.90, 11, 'NOVO', 'ATIVO', NOW(), NOW()),
(59, 6, 4, 5, 'Re:Zero — Começando uma Vida em Outro Mundo Vol. 1 (Light Novel)', 'Light novel de fantasia e suspense de Tappei Nagatsuki sobre Subaru Natsuki e o poder Retorno através da Morte.', 49.90, 9, 'NOVO', 'ATIVO', NOW(), NOW()),
(60, 6, 4, 5, 'O Último Desejo — The Witcher Vol. 1 (Andrzej Sapkowski)', 'Coletânea introdutória de fantasia sombria acompanhando o bruxo caçador de monstros Geralt de Rívia.', 62.90, 10, 'NOVO', 'ATIVO', NOW(), NOW()),
(61, 6, 4, 5, 'Youjo Senki — Vol. 11 (Light Novel — Carlo Zen)', 'Volume 11 da light novel de fantasia militar e estratégia acompanhando Tanya Degurechaff no front.', 69.90, 7, 'NOVO', 'ATIVO', NOW(), NOW()),
(62, 6, 4, 5, 'Shigatsu wa Kimi no Uso (Your Lie in April) — Vol. 1 (Naoshi Arakawa)', 'Mangá dramático e musical sobre o pianista Kousei Arima e a violinista Kaori Miyazono.', 37.90, 11, 'NOVO', 'ATIVO', NOW(), NOW()),

-- Loja 5: Arena Esportes & Aventura (Esportes e Lazer)
(36, 7, 5, 6, 'Par de Halteres Sextavados 10kg', 'Halteres emborrachados com pegada recartilhada cromada, ideais para treino em casa.', 229.90, 6, 'NOVO', 'ATIVO', NOW(), NOW()),
(37, 7, 5, 6, 'Tapete de Yoga TPE 6mm Antiderrapante', 'Tapete ecológico de dupla camada com alça de transporte para yoga, pilates e alongamento.', 89.90, 14, 'NOVO', 'ATIVO', NOW(), NOW()),
(38, 7, 5, 6, 'Bola de Basquete Oficial Couro Composto', 'Tamanho 7 com canaletas profundas para quadras internas e externas.', 149.90, 9, 'NOVO', 'ATIVO', NOW(), NOW()),
(39, 7, 5, 6, 'Capacete de Ciclismo Urbano com LED Traseiro', 'Leve e ventilado, com ajuste giratório de tamanho e luz de sinalização recarregável.', 164.00, 7, 'NOVO', 'ATIVO', NOW(), NOW()),
(40, 7, 5, 6, 'Barraca de Camping 2 Pessoas Impermeável', 'Estrutura leve em fibra de vidro com coluna d água 1500mm e bolsa compacta.', 299.00, 3, 'NOVO', 'ATIVO', NOW(), NOW()),
(41, 7, 5, 6, 'Raquete de Tênis Grafite (Usada)', 'Raquete leve com encordoamento recente, pequenas marcas de uso no aro.', 210.00, 1, 'USADO', 'ATIVO', NOW(), NOW()),

-- Loja 6: Ateliê Urbano Moda (Moda e Acessórios)
(42, 8, 6, 3, 'Jaqueta Corta-Vento Minimalista Preta', 'Tecido repelente à água com capuz ajustável e bolsos com zíper (Tam. M/G).', 189.90, 10, 'NOVO', 'ATIVO', NOW(), NOW()),
(43, 8, 6, 3, 'Tênis Casual Cano Baixo Couro Branco', 'Solado vulcanizado confortável com palmilha anatômica para uso diário.', 259.90, 8, 'NOVO', 'ATIVO', NOW(), NOW()),
(44, 8, 6, 3, 'Relógio Analógico Pulseira de Aço Inox', 'Mostrador minimalista preto com vidro mineral resistente e resistência 5 ATM.', 319.00, 5, 'NOVO', 'ATIVO', NOW(), NOW()),
(45, 8, 6, 3, 'Óculos de Sol Polarizado Armação Acetato', 'Proteção UV400 com lentes polarizadas antirreflexo e estojo rígido incluso.', 139.90, 12, 'NOVO', 'ATIVO', NOW(), NOW()),
(46, 8, 6, 3, 'Carteira Slim de Couro Legítimo', 'Design compacto com espaço para 6 cartões e cédulas, costura reforçada.', 79.90, 15, 'NOVO', 'ATIVO', NOW(), NOW()),

-- Loja 7: Pixel & Tabuleiro Games (Brinquedos e Jogos)
(47, 9, 7, 7, 'Catan — O Jogo (Edição Devir)', 'Clássico moderno de negociação e estratégia para colonizar a ilha de Catan (3 a 4 jogadores).', 279.90, 7, 'NOVO', 'ATIVO', NOW(), NOW()),
(48, 9, 7, 7, 'Ticket to Ride: Europa', 'Jogo de tabuleiro premiado de construção de rotas ferroviárias pela Europa.', 329.90, 5, 'NOVO', 'ATIVO', NOW(), NOW()),
(49, 9, 7, 7, 'Coup — Jogo de Cartas e Blefe', 'Partidas rápidas de dedução, intriga e blefe para 2 a 6 jogadores.', 69.90, 16, 'NOVO', 'ATIVO', NOW(), NOW()),
(50, 9, 7, 7, 'Controle Sem Fio Multiplataforma Hall Effect', 'Joystick com analógicos magnéticos sem drift, compatível com PC, Switch e Android.', 239.00, 8, 'NOVO', 'ATIVO', NOW(), NOW()),
(51, 9, 7, 7, 'Console Portátil Retrô 64GB (Usado)', 'Tela IPS 3.5 polegadas em perfeito funcionamento, acompanha capa protetora.', 289.00, 0, 'USADO', 'ATIVO', NOW(), NOW()),

-- Loja 8: Empório Café & Lar (Casa e Decoração + Outros)
(52, 10, 8, 4, 'Cafeteira Prensa Francesa 600ml Vidro Borossilicato', 'Prepara até 5 xícaras de café encorpado com filtro duplo de aço inox.', 98.00, 14, 'NOVO', 'ATIVO', NOW(), NOW()),
(53, 10, 8, 4, 'Moedor Manual de Café com Lâminas de Cerâmica', 'Regulagem precisa de moagem do espresso à prensa francesa, corpo em inox.', 119.90, 9, 'NOVO', 'ATIVO', NOW(), NOW()),
(54, 10, 8, 8, 'Café Especial em Grãos Torra Média 500g', '100% Arábica de altitude (Sul de Minas), notas sensoriais de chocolate e caramelo.', 58.90, 22, 'NOVO', 'ATIVO', NOW(), NOW()),
(55, 10, 8, 4, 'Chaleira Pescoço de Ganso Aço Inox 800ml', 'Bico fino de precisão ideal para métodos de café coado (V60 e Chemex).', 149.00, 7, 'NOVO', 'ATIVO', NOW(), NOW()),
(56, 10, 8, 8, 'Caneca Térmica Cerâmica 350ml com Tampa', 'Acabamento fosco artesanal com vedação em silicone para escritório.', 49.90, 18, 'NOVO', 'ATIVO', NOW(), NOW());

-- 6. Imagens dos produtos (caminhos relativos servidos pelo volume /app/uploads)
INSERT IGNORE INTO product_images (id, product_id, file_path, display_order) VALUES
-- Loja 1: Tech Store Alpha
(1, 1, '/uploads/mouse-gamer.jpeg', 1),
(2, 2, '/uploads/fone-bluetooth.jpeg', 1),
(3, 3, '/uploads/teclado-mecanico.jpeg', 1),
(4, 4, '/uploads/monitor.jpeg', 1),
(23, 23, '/uploads/ssd.jpeg', 1),
(24, 24, '/uploads/webcam.jpeg', 1),
(25, 25, '/uploads/caixa-som.jpeg', 1),
(26, 26, '/uploads/acessorios-usb.jpeg', 1),
-- Loja 2: Casa & Estilo Beta
(5, 5, '/uploads/luminaria.jpeg', 1),
(7, 7, '/uploads/garrafa-termica.jpeg', 1),
(8, 8, '/uploads/mochila.jpeg', 1),
(27, 27, '/uploads/quadro.jpeg', 1),
(28, 28, '/uploads/suporte-notebook.jpeg', 1),
-- Loja 3: Outlet Express Gama
(9, 9, '/uploads/acessorios-usb.jpeg', 1),
(10, 10, '/uploads/jogo-tabuleiro.jpeg', 1),
(11, 11, '/uploads/acessorios-usb.jpeg', 1),
(29, 29, '/uploads/acessorios-usb.jpeg', 1),
(30, 30, '/uploads/acessorios-usb.jpeg', 1),
(31, 31, '/uploads/kindle.jpeg', 1),
-- Loja 4: Livraria Alexandria & Mangás
(12, 12, '/uploads/duna.jpeg', 1),
(13, 13, '/uploads/senhor-dos-aneis.jpeg', 1),
(14, 14, '/uploads/tokyo-ghoul.jpeg', 1),
(15, 15, '/uploads/ajin.jpeg', 1),
(16, 16, '/uploads/uzumaki.jpeg', 1),
(17, 17, '/uploads/blame.jpeg', 1),
(18, 18, '/uploads/mito-de-sisifo.jpeg', 1),
(19, 19, '/uploads/logh.jpeg', 1),
(20, 20, '/uploads/crime-e-castigo.jpeg', 1),
(21, 21, '/uploads/neuromancer.jpeg', 1),
(22, 22, '/uploads/constituicao-da-liberdade.webp', 1),
(32, 32, '/uploads/monster.jpeg', 1),
(33, 33, '/uploads/20th-century-boys.jpeg', 1),
(34, 34, '/uploads/fundacao.jpeg', 1),
(35, 35, '/uploads/houseki-no-kuni.jpeg', 1),
(57, 57, '/uploads/meridiano-de-sangue.jpg', 1),
(58, 58, '/uploads/guerra-dos-tronos.jpeg', 1),
(59, 59, '/uploads/rezero.jpeg', 1),
(60, 60, '/uploads/the-witcher.jpeg', 1),
(61, 61, '/uploads/youjo-senki.jpg', 1),
(62, 62, '/uploads/shigatsu.webp', 1),
-- Loja 5: Arena Esportes & Aventura
(36, 36, '/uploads/halteres.jpeg', 1),
(37, 37, '/uploads/tapete-yoga.jpeg', 1),
(38, 38, '/uploads/bola-basquete.jpeg', 1),
(39, 39, '/uploads/capacete-bike.jpeg', 1),
(40, 40, '/uploads/barraca.jpeg', 1),
(41, 41, '/uploads/raquete-tenis.jpeg', 1),
-- Loja 6: Ateliê Urbano Moda
(42, 42, '/uploads/jaqueta.jpeg', 1),
(43, 43, '/uploads/tenis.jpeg', 1),
(44, 44, '/uploads/relogio.jpeg', 1),
(45, 45, '/uploads/oculos-sol.jpeg', 1),
(46, 46, '/uploads/carteira.jpeg', 1),
-- Loja 7: Pixel & Tabuleiro Games
(47, 47, '/uploads/jogo-tabuleiro.jpeg', 1),
(48, 48, '/uploads/jogo-tabuleiro.jpeg', 1),
(49, 49, '/uploads/jogo-cartas.jpeg', 1),
(50, 50, '/uploads/controle-gamer.jpeg', 1),
(51, 51, '/uploads/console-retro.jpeg', 1),
-- Loja 8: Empório Café & Lar
(52, 52, '/uploads/kit-cafe.jpeg', 1),
(53, 53, '/uploads/kit-cafe.jpeg', 1),
(54, 54, '/uploads/cafe-graos.jpeg', 1),
(55, 55, '/uploads/kit-cafe.jpeg', 1),
(56, 56, '/uploads/caneca.jpeg', 1);
